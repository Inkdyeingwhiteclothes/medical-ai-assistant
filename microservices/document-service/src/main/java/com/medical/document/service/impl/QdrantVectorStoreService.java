package com.medical.document.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.document.config.QdrantProperties;
import com.medical.document.config.VectorStoreProperties;
import com.medical.document.entity.DocumentChunk;
import com.medical.document.service.VectorStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "rag.vector-store", name = "enabled", havingValue = "true")
public class QdrantVectorStoreService implements VectorStoreService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final QdrantProperties qdrantProperties;
    private final VectorStoreProperties vectorStoreProperties;
    private final AtomicBoolean collectionReady = new AtomicBoolean(false);

    @org.springframework.beans.factory.annotation.Value("${ai.embedding.dimension:1024}")
    private int embeddingDimension;

    public QdrantVectorStoreService(
            @Qualifier("qdrantRestTemplate") RestTemplate restTemplate,
            ObjectMapper objectMapper,
            QdrantProperties qdrantProperties,
            VectorStoreProperties vectorStoreProperties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.qdrantProperties = qdrantProperties;
        this.vectorStoreProperties = vectorStoreProperties;
    }

    @Override
    public void upsertDocumentChunks(List<DocumentChunk> chunks) {
        if (!isActive() || chunks == null || chunks.isEmpty()) {
            return;
        }

        String documentId = chunks.get(0).getDocumentId();
        int totalChunks = chunks.size();
        ensureCollection();
        List<Map<String, Object>> points = new ArrayList<Map<String, Object>>();
        int skippedCount = 0;
        for (DocumentChunk chunk : chunks) {
            List<Double> vector = resolveEmbedding(chunk);
            if (vector == null || vector.isEmpty()) {
                skippedCount++;
                continue;
            }

            Map<String, Object> point = new HashMap<String, Object>();
            point.put("id", chunk.getId());
            point.put("vector", vector);
            point.put("payload", buildPayload(chunk));
            points.add(point);
        }

        if (points.isEmpty()) {
            log.warn("Qdrant文档向量同步跳过，未找到可用向量: documentId={}, totalChunks={}, skippedChunks={}",
                    documentId, totalChunks, skippedCount);
            return;
        }

        log.info("开始同步文档向量到Qdrant: documentId={}, totalChunks={}, upsertPoints={}, skippedChunks={}",
                documentId, totalChunks, points.size(), skippedCount);
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("points", points);
        exchange(HttpMethod.PUT, collectionUrl("/points", true), body);
        log.info("Qdrant文档向量同步完成: documentId={}, totalChunks={}, upsertPoints={}, skippedChunks={}",
                documentId, totalChunks, points.size(), skippedCount);
    }

    @Override
    public void deleteByDocumentId(String documentId) {
        if (!isActive() || documentId == null || documentId.trim().isEmpty()) {
            return;
        }

        ensureCollection();
        log.info("开始删除Qdrant文档向量: documentId={}", documentId);
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("filter", buildDocumentIdFilter(documentId));
        exchange(HttpMethod.POST, collectionUrl("/points/delete", true), body);
        log.info("删除Qdrant文档向量完成: documentId={}", documentId);
    }

    @Override
    public List<DocumentChunk> search(List<Double> embedding, int topK, Double minScore, String metadataFilter) {
        if (!isActive() || embedding == null || embedding.isEmpty()) {
            return Collections.emptyList();
        }

        ensureCollection();

        int fetchLimit = resolveFetchLimit(topK, metadataFilter);
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("vector", embedding);
        body.put("limit", fetchLimit);
        body.put("with_payload", true);
        body.put("with_vector", false);
        if (minScore != null) {
            body.put("score_threshold", minScore);
        }

        if (isJsonObject(metadataFilter)) {
            body.put("filter", buildMetadataFilter(metadataFilter));
        }

        JsonNode root = exchange(HttpMethod.POST, collectionUrl("/points/search", false), body);
        JsonNode result = root.path("result");
        if (!result.isArray()) {
            return Collections.emptyList();
        }

        List<DocumentChunk> chunks = new ArrayList<DocumentChunk>();
        for (JsonNode item : result) {
            DocumentChunk chunk = toDocumentChunk(item);
            if (chunk == null) {
                continue;
            }
            if (matchesMetadataFilter(chunk.getMetadata(), metadataFilter)) {
                chunks.add(chunk);
            }
            if (chunks.size() >= topK) {
                break;
            }
        }
        log.info("Qdrant检索完成: topK={}, minScore={}, metadataFilter={}, resultCount={}",
                topK, minScore, metadataFilter, chunks.size());
        return chunks;
    }

    private boolean isActive() {
        return vectorStoreProperties.isEnabled()
                && "qdrant".equalsIgnoreCase(vectorStoreProperties.getProvider());
    }

    private void ensureCollection() {
        if (collectionReady.get()) {
            return;
        }

        synchronized (collectionReady) {
            if (collectionReady.get()) {
                return;
            }

            Map<String, Object> vectors = new HashMap<String, Object>();
            vectors.put("size", embeddingDimension);
            vectors.put("distance", "Cosine");

            Map<String, Object> body = new HashMap<String, Object>();
            body.put("vectors", vectors);

            try {
                if (!collectionExists()) {
                    log.info("Qdrant集合不存在，开始创建: collection={}, dimension={}",
                            qdrantProperties.getCollection(), embeddingDimension);
                    exchange(HttpMethod.PUT, baseUrl() + "/collections/" + qdrantProperties.getCollection(), body);
                    log.info("Qdrant集合创建完成: collection={}", qdrantProperties.getCollection());
                } else {
                    log.info("Qdrant集合已存在，跳过创建: collection={}", qdrantProperties.getCollection());
                }
                collectionReady.set(true);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to create or update Qdrant collection " + qdrantProperties.getCollection(), e);
            }
        }
    }

    private boolean collectionExists() {
        try {
            exchange(HttpMethod.GET, baseUrl() + "/collections/" + qdrantProperties.getCollection(), null);
            return true;
        } catch (HttpClientErrorException.NotFound notFound) {
            return false;
        }
    }

    private JsonNode exchange(HttpMethod method, String url, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (qdrantProperties.getApiKey() != null && !qdrantProperties.getApiKey().trim().isEmpty()) {
            headers.set("api-key", qdrantProperties.getApiKey().trim());
        }

        HttpEntity<Object> entity = new HttpEntity<Object>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, method, entity, String.class);
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Qdrant request failed with status " + response.getStatusCodeValue());
        }

        try {
            return objectMapper.readTree(response.getBody());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Qdrant response", e);
        }
    }

    private String collectionUrl(String suffix, boolean wait) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(
                baseUrl() + "/collections/" + qdrantProperties.getCollection() + suffix);
        if (wait) {
            builder.queryParam("wait", "true");
        }
        return builder.toUriString();
    }

    private String baseUrl() {
        return String.format("http://%s:%d", qdrantProperties.getHost(), qdrantProperties.getPort());
    }

    private List<Double> resolveEmbedding(DocumentChunk chunk) {
        if (chunk == null) {
            return null;
        }
        if (chunk.getEmbedding() != null && !chunk.getEmbedding().isEmpty()) {
            return chunk.getEmbedding();
        }
        if (chunk.getEmbeddingJson() == null || chunk.getEmbeddingJson().trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(chunk.getEmbeddingJson(), new TypeReference<List<Double>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse embeddingJson for chunk {}", chunk.getId(), e);
            return null;
        }
    }

    private Map<String, Object> buildPayload(DocumentChunk chunk) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("documentId", chunk.getDocumentId());
        payload.put("title", chunk.getTitle());
        payload.put("content", chunk.getContent());
        payload.put("chunkIndex", chunk.getChunkIndex());
        payload.put("metadataRaw", chunk.getMetadata());
        payload.put("metadataMap", parseMetadataMap(chunk.getMetadata()));
        payload.put("createTime", formatCreateTime(chunk.getCreateTime()));
        return payload;
    }

    private String formatCreateTime(LocalDateTime createTime) {
        return createTime == null ? null : createTime.format(DATE_TIME_FORMATTER);
    }

    private Map<String, String> parseMetadataMap(String metadata) {
        if (metadata == null || metadata.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            JsonNode node = objectMapper.readTree(metadata);
            if (!node.isObject()) {
                return Collections.emptyMap();
            }

            Map<String, String> result = new LinkedHashMap<String, String>();
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                JsonNode value = entry.getValue();
                result.put(entry.getKey(), value == null || value.isNull() ? "" : value.asText(value.toString()));
            }
            return result;
        } catch (JsonProcessingException e) {
            return Collections.emptyMap();
        }
    }

    private Map<String, Object> buildDocumentIdFilter(String documentId) {
        Map<String, Object> match = new HashMap<String, Object>();
        match.put("value", documentId);

        Map<String, Object> condition = new HashMap<String, Object>();
        condition.put("key", "documentId");
        condition.put("match", match);

        Map<String, Object> filter = new HashMap<String, Object>();
        filter.put("must", Collections.singletonList(condition));
        return filter;
    }

    private Map<String, Object> buildMetadataFilter(String metadataFilter) {
        try {
            JsonNode root = objectMapper.readTree(metadataFilter);
            List<Map<String, Object>> must = new ArrayList<Map<String, Object>>();
            Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                Map<String, Object> match = new HashMap<String, Object>();
                match.put("value", normalizeJsonValue(entry.getValue()));

                Map<String, Object> condition = new HashMap<String, Object>();
                condition.put("key", "metadataMap." + entry.getKey());
                condition.put("match", match);
                must.add(condition);
            }

            Map<String, Object> filter = new HashMap<String, Object>();
            filter.put("must", must);
            return filter;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid metadataFilter JSON", e);
        }
    }

    private boolean isJsonObject(String metadataFilter) {
        if (metadataFilter == null || metadataFilter.trim().isEmpty()) {
            return false;
        }

        try {
            JsonNode node = objectMapper.readTree(metadataFilter);
            return node.isObject();
        } catch (Exception e) {
            return false;
        }
    }

    private String normalizeJsonValue(JsonNode node) {
        if (node == null || node.isNull()) {
            return "";
        }
        return node.isValueNode() ? node.asText("") : node.toString();
    }

    private int resolveFetchLimit(int topK, String metadataFilter) {
        if (metadataFilter == null || metadataFilter.trim().isEmpty()) {
            return topK;
        }
        return Math.max(topK * 5, 20);
    }

    private DocumentChunk toDocumentChunk(JsonNode item) {
        JsonNode payload = item.path("payload");
        if (payload.isMissingNode() || payload.isNull()) {
            return null;
        }

        DocumentChunk chunk = new DocumentChunk();
        chunk.setId(item.path("id").asText());
        chunk.setDocumentId(payload.path("documentId").asText(null));
        chunk.setTitle(payload.path("title").asText(null));
        chunk.setContent(payload.path("content").asText(null));
        chunk.setChunkIndex(payload.path("chunkIndex").isMissingNode() ? null : payload.path("chunkIndex").asInt());
        chunk.setMetadata(payload.path("metadataRaw").asText(null));
        chunk.setSimilarityScore(item.path("score").isMissingNode() ? null : item.path("score").asDouble());
        return chunk;
    }

    private boolean matchesMetadataFilter(String metadata, String metadataFilter) {
        if (metadataFilter == null || metadataFilter.trim().isEmpty()) {
            return true;
        }
        if (isJsonObject(metadataFilter)) {
            Map<String, String> expected = parseMetadataMap(metadataFilter);
            Map<String, String> actual = parseMetadataMap(metadata);
            for (Map.Entry<String, String> entry : expected.entrySet()) {
                String actualValue = actual.get(entry.getKey());
                if (actualValue == null || !actualValue.equalsIgnoreCase(entry.getValue())) {
                    return false;
                }
            }
            return true;
        }

        return metadata != null && metadata.toLowerCase(Locale.ROOT).contains(metadataFilter.trim().toLowerCase(Locale.ROOT));
    }
}

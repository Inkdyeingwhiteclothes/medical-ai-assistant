package com.medical.chat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.chat.client.DocumentServiceClient;
import com.medical.chat.dto.DocumentChunkDTO;
import com.medical.chat.dto.DocumentChunkSearchRequestDTO;
import com.medical.chat.dto.RetrievedReferenceDTO;
import com.medical.chat.service.EmbeddingService;
import com.medical.chat.service.RAGService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RAGServiceImpl implements RAGService {

    private static final Pattern CITATION_PATTERN = Pattern.compile("\\[(\\d+)]");
    private static final Pattern TRAILING_CITATION_BLOCK_PATTERN = Pattern.compile(
            "(?s)\\n\\s*(?:参考来源|参考资料|参考文献)\\s*[：:]\\s*\\n.*$"
    );

    private final EmbeddingService embeddingService;
    private final DocumentServiceClient documentServiceClient;
    private final ObjectMapper objectMapper;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    @Value("${rag.retrieval.topk:3}")
    private int topK;

    @Value("${rag.retrieval.min_score:0.3}")
    private double minScore;

    @Value("${rag.retrieval.mode:legacy}")
    private String retrievalMode;

    @Override
    public List<RetrievedReferenceDTO> retrieveRelevantReferences(String question) {
        return retrieveRelevantReferences(question, null);
    }

    @Override
    public List<RetrievedReferenceDTO> retrieveRelevantReferences(String question, String metadataFilter) {
        if (!ragEnabled) {
            log.debug("RAG is disabled");
            return Collections.emptyList();
        }

        try {
            List<Double> questionEmbedding = embeddingService.generateEmbedding(question);
            if (questionEmbedding == null) {
                log.warn("Failed to generate question embedding");
                return Collections.emptyList();
            }

            List<RetrievedReferenceDTO> references = useVectorRetrieval()
                    ? retrieveByVector(questionEmbedding, metadataFilter)
                    : retrieveByLegacyScan(questionEmbedding, metadataFilter);

            for (int i = 0; i < references.size(); i++) {
                references.get(i).setIndex(i + 1);
            }

            log.info("Retrieved {} references with metadataFilter={} mode={}", references.size(), metadataFilter, retrievalMode);
            return references;
        } catch (Exception e) {
            log.error("RAG retrieval failed", e);
            return Collections.emptyList();
        }
    }

    private boolean useVectorRetrieval() {
        return "vector".equalsIgnoreCase(retrievalMode);
    }
//余弦匹配参数配置
    private List<RetrievedReferenceDTO> retrieveByVector(List<Double> questionEmbedding, String metadataFilter) {
        DocumentChunkSearchRequestDTO request = DocumentChunkSearchRequestDTO.builder()
                .embedding(questionEmbedding)
                .topK(topK)
                .minScore(minScore)
                .metadataFilter(metadataFilter)
                .build();

        Result<List<DocumentChunkDTO>> result = documentServiceClient.searchChunks(request);
        if (result == null || result.getCode() != 200 || result.getData() == null) {
            log.warn("Failed to search document chunks via vector store: {}", result != null ? result.getMessage() : "null result");
            return Collections.emptyList();
        }

        return result.getData().stream()
                .map(chunk -> RetrievedReferenceDTO.builder()
                        .chunkId(chunk.getId())
                        .documentId(chunk.getDocumentId())
                        .title(chunk.getTitle())
                        .chunkIndex(chunk.getChunkIndex())
                        .content(chunk.getContent())
                        .similarityScore(chunk.getSimilarityScore() == null ? 0.0 : chunk.getSimilarityScore())
                        .build())
                .collect(Collectors.toList());
    }
//
    private List<RetrievedReferenceDTO> retrieveByLegacyScan(List<Double> questionEmbedding, String metadataFilter) {
        Result<List<DocumentChunkDTO>> result = documentServiceClient.getAllChunks();
        if (result == null || result.getCode() != 200 || result.getData() == null) {
            log.warn("Failed to load document chunks: {}", result != null ? result.getMessage() : "null result");
            return Collections.emptyList();
        }

        List<DocumentChunkDTO> filteredChunks = result.getData().stream()
                .filter(chunk -> matchesMetadataFilter(chunk, metadataFilter))
                .collect(Collectors.toList());

        if (filteredChunks.isEmpty()) {
            log.info("No chunks available after metadata filtering");
            return Collections.emptyList();
        }

        List<ChunkWithScore> scoredChunks = new ArrayList<ChunkWithScore>();
        for (DocumentChunkDTO chunk : filteredChunks) {
            if (!hasText(chunk.getEmbeddingJson())) {
                continue;
            }

            try {
                List<Double> chunkEmbedding = objectMapper.readValue(
                        chunk.getEmbeddingJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Double.class)
                );
                double similarity = cosineSimilarity(questionEmbedding, chunkEmbedding);
                if (similarity >= minScore) {
                    scoredChunks.add(new ChunkWithScore(chunk, similarity));
                }
            } catch (Exception e) {
                log.error("Failed to parse embedding for chunk {}", chunk.getId(), e);
            }
        }
//返回的向量进行排序
        return scoredChunks.stream()
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .limit(topK)
                .map(ChunkWithScore::toReference)
                .collect(Collectors.toList());
    }

    @Override
    public String formatReferencesForPrompt(List<RetrievedReferenceDTO> references) {
        if (references == null || references.isEmpty()) {
            return "";
        }

        return references.stream()
                .map(reference -> String.format(
                        "[%d]\n标题: %s\n文档ID: %s\n分块序号: %s\n内容: %s",
                        reference.getIndex(),
                        safeValue(reference.getTitle()),
                        safeValue(reference.getDocumentId()),
                        reference.getChunkIndex() == null ? "-" : reference.getChunkIndex(),
                        safeValue(reference.getContent())))
                .collect(Collectors.joining("\n\n"));
    }

    @Override
    public String buildCitationAppendix(String answer, List<RetrievedReferenceDTO> references) {
        if (!hasText(answer) || references == null || references.isEmpty()) {
            return "";
        }

        Set<Integer> citedIndexes = extractCitedIndexes(answer);
        if (citedIndexes.isEmpty()) {
            return "";
        }

        Map<Integer, RetrievedReferenceDTO> referenceMap = references.stream()
                .collect(Collectors.toMap(
                        RetrievedReferenceDTO::getIndex,
                        reference -> reference,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        List<String> lines = new ArrayList<String>();
        for (Integer citedIndex : citedIndexes) {
            RetrievedReferenceDTO reference = referenceMap.get(citedIndex);
            if (reference == null) {
                continue;
            }
            lines.add(String.format(
                    "[%d] 标题：%s；文档ID：%s；分块序号：%s%n分块内容：%s",
                    reference.getIndex(),
                    safeValue(reference.getTitle()),
                    safeValue(reference.getDocumentId()),
                    reference.getChunkIndex() == null ? "-" : reference.getChunkIndex(),
                    summarizeContent(reference.getContent())
            ));
        }

        if (lines.isEmpty()) {
            return "";
        }

        return "\n\n参考来源：\n" + String.join("\n\n", lines);
    }

    @Override
    public String normalizeAnswerWithCitations(String answer, List<RetrievedReferenceDTO> references) {
        if (!hasText(answer)) {
            return answer;
        }

        String normalizedAnswer = stripTrailingCitationBlock(answer).trim();
        String citationAppendix = buildCitationAppendix(normalizedAnswer, references);
        if (citationAppendix.isEmpty()) {
            return normalizedAnswer;
        }
        return normalizedAnswer + citationAppendix;
    }

    private String stripTrailingCitationBlock(String answer) {
        Matcher matcher = TRAILING_CITATION_BLOCK_PATTERN.matcher(answer);
        if (!matcher.find()) {
            return answer;
        }
        return answer.substring(0, matcher.start());
    }

    private Set<Integer> extractCitedIndexes(String answer) {
        Set<Integer> citedIndexes = new LinkedHashSet<Integer>();
        Matcher matcher = CITATION_PATTERN.matcher(answer);
        while (matcher.find()) {
            citedIndexes.add(Integer.parseInt(matcher.group(1)));
        }
        return citedIndexes;
    }

    private boolean matchesMetadataFilter(DocumentChunkDTO chunk, String metadataFilter) {
        if (!hasText(metadataFilter)) {
            return true;
        }
        if (chunk == null || !hasText(chunk.getMetadata())) {
            return false;
        }

        String filter = metadataFilter.trim();
        String metadata = chunk.getMetadata().trim();

        try {
            JsonNode filterNode = objectMapper.readTree(filter);
            JsonNode metadataNode = objectMapper.readTree(metadata);
            if (filterNode != null && metadataNode != null && filterNode.isObject() && metadataNode.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> fields = filterNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    JsonNode actual = metadataNode.get(entry.getKey());
                    if (actual == null || !normalizeJsonValue(actual).equalsIgnoreCase(normalizeJsonValue(entry.getValue()))) {
                        return false;
                    }
                }
                return true;
            }
        } catch (Exception ignored) {
            // Ignore JSON parsing errors and fall back to plain-text matching.
        }

        return metadata.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
    }

    private String normalizeJsonValue(JsonNode node) {
        if (node == null || node.isNull()) {
            return "";
        }
        return node.isValueNode() ? node.asText("") : node.toString();
    }

    private String safeValue(String value) {
        return hasText(value) ? value : "-";
    }

    private String summarizeContent(String value) {
        if (!hasText(value)) {
            return "-";
        }

        String normalized = value.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= 220) {
            return normalized;
        }

        return normalized.substring(0, 220) + "...";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
// 余弦相似度计算
    private double cosineSimilarity(List<Double> vec1, List<Double> vec2) {
        if (vec1 == null || vec2 == null || vec1.size() != vec2.size()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.size(); i++) {
            dotProduct += vec1.get(i) * vec2.get(i);
            norm1 += vec1.get(i) * vec1.get(i);
            norm2 += vec2.get(i) * vec2.get(i);
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private static class ChunkWithScore {
        private final DocumentChunkDTO chunk;
        private final double score;

        private ChunkWithScore(DocumentChunkDTO chunk, double score) {
            this.chunk = chunk;
            this.score = score;
        }

        private RetrievedReferenceDTO toReference() {
            return RetrievedReferenceDTO.builder()
                    .chunkId(chunk.getId())
                    .documentId(chunk.getDocumentId())
                    .title(chunk.getTitle())
                    .chunkIndex(chunk.getChunkIndex())
                    .content(chunk.getContent())
                    .similarityScore(score)
                    .build();
        }
    }
}

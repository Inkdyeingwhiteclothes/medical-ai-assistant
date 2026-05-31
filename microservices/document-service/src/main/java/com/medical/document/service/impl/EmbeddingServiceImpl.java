package com.medical.document.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.document.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.embedding.api.url}")
    private String embeddingApiUrl;

    @Value("${ai.embedding.api.key}")
    private String embeddingApiKey;

    @Value("${ai.embedding.model}")
    private String embeddingModel;

    @Value("${ai.embedding.dimension:1024}")
    private int embeddingDimension;

    @Value("${ai.embedding.fallback.enabled:true}")
    private boolean fallbackEnabled;

    @Override
    public List<Double> generateEmbedding(String text) {
        try {
            if (text == null || text.trim().isEmpty()) {
                log.warn("文本为空，返回零向量");
                return generateZeroVector();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(embeddingApiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", embeddingModel);
            requestBody.put("input", text);
            requestBody.put("dimensions", embeddingDimension);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.debug("调用 Embedding API: url={}, model={}, dimensions={}", embeddingApiUrl, embeddingModel, embeddingDimension);
            ResponseEntity<String> response = restTemplate.postForEntity(embeddingApiUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                JsonNode data = jsonNode.get("data");

                if (data != null && data.isArray() && data.size() > 0) {
                    JsonNode embedding = data.get(0).get("embedding");
                    if (embedding != null && embedding.isArray()) {
                        List<Double> vector = new ArrayList<>();
                        for (JsonNode value : embedding) {
                            vector.add(value.asDouble());
                        }
                        log.debug("成功生成向量，维度: {}", vector.size());
                        return vector;
                    }
                }
            }

            log.error("Embedding API 响应格式异常");
            return fallbackEnabled ? generateZeroVector() : null;

        } catch (Exception e) {
            log.error("生成向量失败: url={}, model={}, dimensions={}", embeddingApiUrl, embeddingModel, embeddingDimension, e);
            return fallbackEnabled ? generateZeroVector() : null;
        }
    }

    @Override
    public List<List<Double>> generateEmbeddings(List<String> texts) {
        return texts.stream()
                .map(this::generateEmbedding)
                .collect(Collectors.toList());
    }

    @Override
    public double cosineSimilarity(List<Double> vec1, List<Double> vec2) {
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

    /**
     * 生成零向量（降级方案）
     */
    private List<Double> generateZeroVector() {
        List<Double> vector = new ArrayList<>();
        for (int i = 0; i < 1024; i++) {
            vector.add(0.0);
        }
        return vector;
    }
}

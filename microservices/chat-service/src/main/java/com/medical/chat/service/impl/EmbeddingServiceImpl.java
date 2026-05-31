package com.medical.chat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.chat.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RefreshScope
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

    @Override
    public List<Double> generateEmbedding(String text) {
        try {
            if (text == null || text.trim().isEmpty()) {
                return null;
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
                        return vector;
                    }
                }
            }

            return null;

        } catch (Exception e) {
            log.error("生成向量失败: url={}, model={}, dimensions={}", embeddingApiUrl, embeddingModel, embeddingDimension, e);
            return null;
        }
    }
}

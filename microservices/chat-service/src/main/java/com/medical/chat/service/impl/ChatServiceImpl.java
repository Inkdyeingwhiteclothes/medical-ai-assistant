package com.medical.chat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.chat.config.AiModelProperties;
import com.medical.chat.dto.FewShotExampleDTO;
import com.medical.chat.dto.PromptConfigDTO;
import com.medical.chat.dto.RetrievedReferenceDTO;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.service.ChatService;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.PromptConfigService;
import com.medical.chat.service.RAGService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RAGService ragService;
    private final ChatSessionService chatSessionService;
    private final PromptConfigService promptConfigService;
    private final AiModelProperties aiModelProperties;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    @Value("${prompt.context.max_turns:5}")
    private int maxContextTurns;

    @Value("${prompt.fewshot.enabled:true}")
    private boolean fewShotEnabled;

    @Override
    public String sendQuestion(String question) {
        return sendQuestion(question, "default", null, null);
    }

    @Override
    public String sendQuestion(String question, String sessionId) {
        return sendQuestion(question, sessionId, null, null);
    }

    @Override
    public String sendQuestion(String question, String sessionId, String modelKey) {
        return sendQuestion(question, sessionId, modelKey, null);
    }

    @Override
    public String sendQuestion(String question, String sessionId, String modelKey, String metadataFilter) {
        try {
            String resolvedModelKey = resolveModelKey(modelKey);
            AiModelProperties.ModelConfig modelConfig = resolveModelConfig(resolvedModelKey);
            log.info("Received medical question: {}, sessionId={}, model={}", question, sessionId, resolvedModelKey);

            List<Map<String, String>> messages = new ArrayList<>();
            PromptConfigDTO promptConfig = promptConfigService.getConfig();
            List<RetrievedReferenceDTO> references = ragEnabled
                    ? ragService.retrieveRelevantReferences(question, metadataFilter)
                    : Collections.emptyList();
            String systemPrompt = buildSystemPrompt(promptConfig, references);

            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);

            appendFewShotMessages(messages, promptConfig);
            appendHistoryMessages(messages, sessionId);

            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", question);
            messages.add(userMessage);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (hasText(modelConfig.getKey())) {
                headers.setBearerAuth(modelConfig.getKey().trim());
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelConfig.getModelName());
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);
            requestBody.put("stream", false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            log.info("Calling model endpoint: {}, upstreamModel={}", resolvedModelKey, modelConfig.getModelName());

            ResponseEntity<String> response = restTemplate.postForEntity(modelConfig.getUrl(), entity, String.class);
            String responseBody = response.getBody();
            log.debug("Model response body: {}", responseBody);

            if (response.getStatusCode().is2xxSuccessful() && responseBody != null) {
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode choices = jsonNode.get("choices");

                if (choices != null && choices.isArray() && !choices.isEmpty()) {
                    JsonNode firstChoice = choices.get(0);
                    JsonNode message = firstChoice.get("message");
                    if (message != null) {
                        JsonNode content = message.get("content");
                        if (content != null) {
                            String answer = ragService.normalizeAnswerWithCitations(content.asText(), references);
                            log.info("Successfully generated sync answer, length={}", answer.length());
                            return answer;
                        }
                    }
                }

                log.error("Unexpected model response format: {}", responseBody);
                return "抱歉，AI 服务返回了异常格式的响应，请稍后重试。";
            }

            log.error("Model request failed, status={}", response.getStatusCode());
            return "抱歉，AI 服务暂时不可用，请稍后重试。";
        } catch (Exception e) {
            log.error("Error while calling model endpoint", e);
            return "抱歉，AI 服务暂时不可用：" + e.getMessage();
        }
    }

    private String resolveModelKey(String modelKey) {
        if (!hasText(modelKey)) {
            return aiModelProperties.getDefaultModel();
        }

        String normalized = modelKey.trim();
        if ("deepseek-chat".equals(normalized)) {
            return "deepseek-v4-flash";
        }
        if ("deepseek-reasoner".equals(normalized)) {
            return "deepseek-v4-pro";
        }
        return normalized;
    }

    private AiModelProperties.ModelConfig resolveModelConfig(String modelKey) {
        AiModelProperties.ModelConfig modelConfig = aiModelProperties.getModels().get(modelKey);
        if (modelConfig == null || !modelConfig.isEnabled()) {
            throw new IllegalArgumentException("Unsupported model: " + modelKey);
        }
        if (!hasText(modelConfig.getUrl())) {
            throw new IllegalArgumentException("Model URL is not configured: " + modelKey);
        }
        if (!hasText(modelConfig.getModelName())) {
            modelConfig.setModelName(modelKey);
        }
        return modelConfig;
    }

    private boolean hasText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private String buildSystemPrompt(PromptConfigDTO promptConfig, List<RetrievedReferenceDTO> references) {
        if (references == null || references.isEmpty()) {
            return promptConfig.getBaseSystemPrompt() + "\n\n" + promptConfig.getMedicalDisclaimer();
        }

        log.info("RAG enabled for sync chat, retrieved {} references", references.size());
        return promptConfig.getSystemPromptWithContext()
                + "\n\nReference materials:\n"
                + ragService.formatReferencesForPrompt(references)
                + "\n\nAnswer requirements:\n"
                + "1. Prefer the reference materials and do not invent facts outside them.\n"
                + "2. For factual medical guidance, add source indexes such as [1] or [1][2].\n"
                + "3. If a conclusion is not covered, say the references do not mention it directly.\n"
                + "4. Do not repeat the original reference text at the end of the answer.\n\n"
                + promptConfig.getMedicalDisclaimer();
    }

    private void appendHistoryMessages(List<Map<String, String>> messages, String sessionId) {
        if (!hasText(sessionId)) {
            return;
        }

        try {
            List<ChatMessage> historyMessages = chatSessionService.getRecentSessionMessages(sessionId, maxContextTurns * 2);
            int maxHistoryMessages = maxContextTurns * 2;
            int startIndex = Math.max(0, historyMessages.size() - maxHistoryMessages);

            for (int i = startIndex; i < historyMessages.size(); i++) {
                ChatMessage msg = historyMessages.get(i);
                Map<String, String> historyMsg = new HashMap<>();
                historyMsg.put("role", msg.getRole());
                historyMsg.put("content", msg.getContent());
                messages.add(historyMsg);
            }
            log.debug("Loaded {} sync history messages (max {} turns)", historyMessages.size() - startIndex, maxContextTurns);
        } catch (Exception e) {
            log.warn("Failed to load sync history messages: {}", e.getMessage());
        }
    }

    private void appendFewShotMessages(List<Map<String, String>> messages, PromptConfigDTO promptConfig) {
        if (!fewShotEnabled || promptConfig == null || promptConfig.getFewShotExamples() == null) {
            return;
        }

        for (FewShotExampleDTO example : promptConfig.getFewShotExamples()) {
            if (example == null || !hasText(example.getUser()) || !hasText(example.getAssistant())) {
                continue;
            }
            messages.add(createMessage("user", example.getUser().trim()));
            messages.add(createMessage("assistant", example.getAssistant().trim()));
        }
    }

    private Map<String, String> createMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }
}

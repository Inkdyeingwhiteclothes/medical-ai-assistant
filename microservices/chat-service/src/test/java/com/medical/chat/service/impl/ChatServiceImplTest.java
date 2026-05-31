package com.medical.chat.service.impl;

import com.medical.chat.config.AiModelProperties;
import com.medical.chat.dto.PromptConfigDTO;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.PromptConfigService;
import com.medical.chat.service.RAGService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceImplTest {

    private RestTemplate restTemplate;
    private RAGService ragService;
    private ChatServiceImpl chatService;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        ragService = mock(RAGService.class);
        ChatSessionService chatSessionService = mock(ChatSessionService.class);
        PromptConfigService promptConfigService = mock(PromptConfigService.class);
        PromptConfigDTO promptConfig = new PromptConfigDTO();
        promptConfig.setBaseSystemPrompt("base");
        promptConfig.setSystemPromptWithContext("with context");
        promptConfig.setMedicalDisclaimer("disclaimer");
        when(promptConfigService.getConfig()).thenReturn(promptConfig);

        AiModelProperties aiModelProperties = new AiModelProperties();
        aiModelProperties.setDefaultModel("deepseek-v4-flash");
        AiModelProperties.ModelConfig modelConfig = new AiModelProperties.ModelConfig();
        modelConfig.setEnabled(true);
        modelConfig.setUrl("http://mock-ai");
        modelConfig.setModelName("deepseek-v4-flash");
        aiModelProperties.setModels(Collections.singletonMap("deepseek-v4-flash", modelConfig));

        chatService = new ChatServiceImpl(
                restTemplate,
                ragService,
                chatSessionService,
                promptConfigService,
                aiModelProperties
        );
    }

    @Test
    void shouldNormalizeAnswerWithSharedRagMethod() {
        String responseBody = "{\"choices\":[{\"message\":{\"content\":\"raw answer [1]\\n\\n参考来源：\\n[1] duplicate\"}}]}";
        when(restTemplate.postForEntity(eq("http://mock-ai"), any(HttpEntity.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));
        when(ragService.retrieveRelevantReferences("question", null)).thenReturn(Collections.emptyList());
        when(ragService.normalizeAnswerWithCitations("raw answer [1]\n\n参考来源：\n[1] duplicate", Collections.emptyList()))
                .thenReturn("raw answer [1]\n\n参考来源：\n[1] normalized");

        String answer = chatService.sendQuestion("question", "session-1", null, null);

        assertEquals("raw answer [1]\n\n参考来源：\n[1] normalized", answer);
        verify(ragService).normalizeAnswerWithCitations("raw answer [1]\n\n参考来源：\n[1] duplicate", Collections.emptyList());
    }
}

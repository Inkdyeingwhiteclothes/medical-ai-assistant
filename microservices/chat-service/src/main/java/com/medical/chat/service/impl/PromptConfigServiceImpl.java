package com.medical.chat.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.chat.dto.FewShotExampleDTO;
import com.medical.chat.dto.PromptConfigDTO;
import com.medical.chat.entity.PromptConfig;
import com.medical.chat.mapper.PromptConfigMapper;
import com.medical.chat.service.PromptConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PromptConfigServiceImpl implements PromptConfigService {

    private static final long DEFAULT_CONFIG_ID = 1L;
    private static final TypeReference<List<FewShotExampleDTO>> FEW_SHOT_LIST_TYPE = new TypeReference<List<FewShotExampleDTO>>() {
    };

    private final PromptConfigMapper promptConfigMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${prompt.system.base:你是一名专业的医疗AI助手，请用通俗易懂的语言回答用户的医疗健康问题。}")
    private String defaultBaseSystemPrompt;

    @Value("${prompt.system.with_context:你是一名专业的医疗AI助手，请基于提供的参考资料，用通俗易懂的语言回答用户的医疗健康问题。}")
    private String defaultSystemPromptWithContext;

    @Value("${prompt.medical_disclaimer:注意：你提供的建议仅供参考，不能替代专业医疗诊断。如有严重症状或紧急情况，请及时就医或拨打急救电话。}")
    private String defaultMedicalDisclaimer;

    @Override
    public PromptConfigDTO getConfig() {
        return toDTO(loadOrCreateConfig());
    }

    @Override
    public synchronized PromptConfigDTO updateConfig(PromptConfigDTO promptConfigDTO) {
        PromptConfig config = loadOrCreateConfig();
        config.setBaseSystemPrompt(normalize(
                promptConfigDTO == null ? null : promptConfigDTO.getBaseSystemPrompt(),
                defaultBaseSystemPrompt));
        config.setSystemPromptWithContext(normalize(
                promptConfigDTO == null ? null : promptConfigDTO.getSystemPromptWithContext(),
                defaultSystemPromptWithContext));
        config.setMedicalDisclaimer(normalize(
                promptConfigDTO == null ? null : promptConfigDTO.getMedicalDisclaimer(),
                defaultMedicalDisclaimer));
        config.setFewShotExamplesJson(serializeFewShotExamples(
                promptConfigDTO == null ? null : promptConfigDTO.getFewShotExamples()));
        config.setUpdateTime(LocalDateTime.now());
        promptConfigMapper.updateById(config);
        return toDTO(config);
    }

    private synchronized PromptConfig loadOrCreateConfig() {
        PromptConfig config = promptConfigMapper.selectById(DEFAULT_CONFIG_ID);
        if (config != null) {
            return config;
        }

        LocalDateTime now = LocalDateTime.now();
        PromptConfig initialConfig = new PromptConfig();
        initialConfig.setId(DEFAULT_CONFIG_ID);
        initialConfig.setBaseSystemPrompt(defaultBaseSystemPrompt);
        initialConfig.setSystemPromptWithContext(defaultSystemPromptWithContext);
        initialConfig.setMedicalDisclaimer(defaultMedicalDisclaimer);
        initialConfig.setFewShotExamplesJson("[]");
        initialConfig.setCreateTime(now);
        initialConfig.setUpdateTime(now);
        promptConfigMapper.insert(initialConfig);
        return initialConfig;
    }

    private PromptConfigDTO toDTO(PromptConfig source) {
        PromptConfigDTO config = new PromptConfigDTO();
        config.setBaseSystemPrompt(source.getBaseSystemPrompt());
        config.setSystemPromptWithContext(source.getSystemPromptWithContext());
        config.setMedicalDisclaimer(source.getMedicalDisclaimer());
        config.setFewShotExamples(parseFewShotExamples(source.getFewShotExamplesJson()));
        return config;
    }

    private String normalize(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private String serializeFewShotExamples(List<FewShotExampleDTO> examples) {
        List<FewShotExampleDTO> normalizedExamples = normalizeFewShotExamples(examples);
        try {
            return objectMapper.writeValueAsString(normalizedExamples);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<FewShotExampleDTO> parseFewShotExamples(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }

        try {
            List<FewShotExampleDTO> examples = objectMapper.readValue(json, FEW_SHOT_LIST_TYPE);
            return normalizeFewShotExamples(examples);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<FewShotExampleDTO> normalizeFewShotExamples(List<FewShotExampleDTO> examples) {
        if (examples == null || examples.isEmpty()) {
            return Collections.emptyList();
        }

        List<FewShotExampleDTO> normalized = new ArrayList<>();
        for (FewShotExampleDTO example : examples) {
            if (example == null || !StringUtils.hasText(example.getUser()) || !StringUtils.hasText(example.getAssistant())) {
                continue;
            }

            FewShotExampleDTO item = new FewShotExampleDTO();
            item.setUser(example.getUser().trim());
            item.setAssistant(example.getAssistant().trim());
            normalized.add(item);
        }
        return normalized;
    }
}

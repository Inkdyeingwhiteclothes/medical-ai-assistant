package com.medical.chat.dto;

import lombok.Data;

import java.util.List;

@Data
public class PromptConfigDTO {
    private String baseSystemPrompt;
    private String systemPromptWithContext;
    private String medicalDisclaimer;
    private List<FewShotExampleDTO> fewShotExamples;
}

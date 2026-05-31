package com.medical.chat.service;

import com.medical.chat.dto.PromptConfigDTO;

public interface PromptConfigService {

    PromptConfigDTO getConfig();

    PromptConfigDTO updateConfig(PromptConfigDTO promptConfigDTO);
}

package com.medical.chat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "ai")
public class AiModelProperties {

    private String defaultModel = "deepseek-v4-flash";

    private Map<String, ModelConfig> models = new LinkedHashMap<>();

    @Data
    public static class ModelConfig {
        private String label;
        private String url;
        private String key;
        private String modelName;
        private boolean enabled = true;
        private boolean streamSupported = true;
    }
}

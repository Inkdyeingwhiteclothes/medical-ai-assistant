package com.medical.document.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "rag.vector-store")
public class VectorStoreProperties {

    private boolean enabled = false;

    private String provider = "qdrant";
}

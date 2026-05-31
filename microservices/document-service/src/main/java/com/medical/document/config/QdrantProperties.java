package com.medical.document.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "rag.qdrant")
public class QdrantProperties {

    private String host = "localhost";

    private int port = 6333;

    private String collection = "document_chunks";

    private String apiKey;

    private int timeoutMs = 5000;

    private Backfill backfill = new Backfill();

    @Data
    public static class Backfill {
        private boolean onStartup = false;
        private int batchSize = 100;
    }
}

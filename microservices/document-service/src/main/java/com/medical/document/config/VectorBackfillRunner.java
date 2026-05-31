package com.medical.document.config;

import com.medical.document.service.VectorBackfillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class VectorBackfillRunner implements ApplicationRunner {

    private final VectorStoreProperties vectorStoreProperties;
    private final QdrantProperties qdrantProperties;
    private final VectorBackfillService vectorBackfillService;

    @Override
    public void run(ApplicationArguments args) {
        if (!vectorStoreProperties.isEnabled() || !qdrantProperties.getBackfill().isOnStartup()) {
            return;
        }

        log.info("Starting vector backfill on startup");
        vectorBackfillService.backfillAll(qdrantProperties.getBackfill().getBatchSize());
    }
}

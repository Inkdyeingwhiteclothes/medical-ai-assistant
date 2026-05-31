package com.medical.document.service.impl;

import com.medical.document.entity.DocumentChunk;
import com.medical.document.service.VectorStoreService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@ConditionalOnProperty(prefix = "rag.vector-store", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpVectorStoreService implements VectorStoreService {

    @Override
    public void upsertDocumentChunks(List<DocumentChunk> chunks) {
    }

    @Override
    public void deleteByDocumentId(String documentId) {
    }

    @Override
    public List<DocumentChunk> search(List<Double> embedding, int topK, Double minScore, String metadataFilter) {
        return Collections.emptyList();
    }
}

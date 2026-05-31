package com.medical.document.service;

import com.medical.document.entity.DocumentChunk;

import java.util.List;

public interface VectorStoreService {

    void upsertDocumentChunks(List<DocumentChunk> chunks);

    void deleteByDocumentId(String documentId);

    List<DocumentChunk> search(List<Double> embedding, int topK, Double minScore, String metadataFilter);
}

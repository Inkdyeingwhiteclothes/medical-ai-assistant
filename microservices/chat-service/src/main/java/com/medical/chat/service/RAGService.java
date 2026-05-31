package com.medical.chat.service;

import com.medical.chat.dto.RetrievedReferenceDTO;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG 检索增强生成服务
 */
public interface RAGService {
    
    List<RetrievedReferenceDTO> retrieveRelevantReferences(String question);

    List<RetrievedReferenceDTO> retrieveRelevantReferences(String question, String metadataFilter);

    default List<String> retrieveRelevantDocuments(String question) {
        return retrieveRelevantReferences(question).stream()
                .map(RetrievedReferenceDTO::getContent)
                .collect(Collectors.toList());
    }

    default List<String> retrieveRelevantDocuments(String question, String metadataFilter) {
        return retrieveRelevantReferences(question, metadataFilter).stream()
                .map(RetrievedReferenceDTO::getContent)
                .collect(Collectors.toList());
    }

    String formatReferencesForPrompt(List<RetrievedReferenceDTO> references);

    String buildCitationAppendix(String answer, List<RetrievedReferenceDTO> references);

    String normalizeAnswerWithCitations(String answer, List<RetrievedReferenceDTO> references);
}

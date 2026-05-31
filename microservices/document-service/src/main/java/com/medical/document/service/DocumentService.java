package com.medical.document.service;

import com.medical.document.dto.DocumentChunkSearchRequest;
import com.medical.document.entity.DocumentChunk;
import com.medical.document.entity.DocumentInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {
    String processDocument(String title, String content, String metadata);
    String processDocumentFile(MultipartFile file, String metadata);
    List<String> chunkText(String text, int chunkSize, int overlap);
    List<DocumentChunk> getDocumentChunks(String documentId);
    List<DocumentChunk> getAllChunks();
    void deleteDocument(String documentId);
    String updateDocument(String documentId, String title, String content, String metadata);
    void updateDocumentMetadata(String documentId, String title, String metadata);
    List<DocumentInfo> listDocuments();
    List<DocumentChunk> searchChunks(DocumentChunkSearchRequest request);
}

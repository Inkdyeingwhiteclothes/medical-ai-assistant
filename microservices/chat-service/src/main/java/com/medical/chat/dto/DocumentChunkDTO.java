package com.medical.chat.dto;

import lombok.Data;

/**
 * 文档块 DTO
 */
@Data
public class DocumentChunkDTO {
    private String id;
    private String documentId;
    private String title;
    private String content;
    private String embeddingJson;
    private Integer chunkIndex;
    private String metadata;
    private Double similarityScore;
}

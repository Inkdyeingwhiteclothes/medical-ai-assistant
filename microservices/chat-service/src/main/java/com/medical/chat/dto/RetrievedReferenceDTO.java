package com.medical.chat.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RetrievedReferenceDTO {
    private int index;
    private String chunkId;
    private String documentId;
    private String title;
    private Integer chunkIndex;
    private String content;
    private double similarityScore;
}

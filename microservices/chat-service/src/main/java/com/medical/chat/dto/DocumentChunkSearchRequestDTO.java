package com.medical.chat.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DocumentChunkSearchRequestDTO {

    private List<Double> embedding;

    private Integer topK;

    private Double minScore;

    private String metadataFilter;
}

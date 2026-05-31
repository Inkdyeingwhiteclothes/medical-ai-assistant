package com.medical.document.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class DocumentChunkSearchRequest {

    @NotEmpty(message = "embedding不能为空")
    private List<Double> embedding;

    @Min(value = 1, message = "topK必须大于0")
    private Integer topK = 3;

    private Double minScore;

    private String metadataFilter;
}

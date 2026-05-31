package com.medical.document.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DocumentMetadataUpdateDTO {

    @NotBlank(message = "文档标题不能为空")
    private String title;

    private String metadata;
}

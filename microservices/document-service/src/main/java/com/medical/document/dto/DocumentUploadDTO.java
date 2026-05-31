package com.medical.document.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DocumentUploadDTO {

    @NotBlank(message = "文档标题不能为空")
    private String title;

    @NotBlank(message = "文档内容不能为空")
    private String content;

    private String metadata;
}

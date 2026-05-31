package com.medical.chat.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ChatRequestDTO {

    @NotBlank(message = "问题不能为空")
    private String question;

    private String sessionId;

    /**
     * 前端选择的模型标识，例如 deepseek-v4-flash / deepseek-v4-pro / medical-local-r1
     */
    @JsonAlias("modelKey")
    private String model;

    @JsonAlias({"metadata", "filter"})
    private String metadataFilter;
}

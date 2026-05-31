package com.medical.chat.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("prompt_config")
public class PromptConfig {

    @TableId
    private Long id;

    private String baseSystemPrompt;

    private String systemPromptWithContext;

    private String medicalDisclaimer;

    @TableField("few_shot_examples")
    private String fewShotExamplesJson;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

package com.medical.document.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("document_chunk")
public class DocumentChunk {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String documentId;

    private String title;

    private String content;

    @TableField(exist = false)
    private List<Double> embedding;

    @TableField("embedding_json")
    private String embeddingJson;

    @TableField(exist = false)
    private Double similarityScore;

    private Integer chunkIndex;

    private String metadata;

    private LocalDateTime createTime;
}

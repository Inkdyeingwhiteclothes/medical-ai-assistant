package com.medical.document.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("document_info")
public class DocumentInfo {
    @TableId
    private String documentId;
    private String title;
    private String metadata;
    private String filePath;      // 原始文件路径
    private String fileName;      // 原始文件名
    private Long fileSize;        // 文件大小(字节)
    private String fileType;      // 文件类型
    private String uploadUser;    // 上传用户
    private Integer chunkCount;
    private String processStatus; // 处理状态: PROCESSING, COMPLETED, FAILED
    private String errorMessage;  // 错误信息
    private LocalDateTime processTime; // 处理完成时间
    private LocalDateTime createTime;
}

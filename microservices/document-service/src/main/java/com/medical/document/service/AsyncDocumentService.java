package com.medical.document.service;

import org.springframework.web.multipart.MultipartFile;

public interface AsyncDocumentService {
    /**
     * 异步处理文档文件
     * @param file 上传的文件
     * @param documentId 文档ID
     * @param metadata 元数据
     */
    void processDocumentAsync(MultipartFile file, String documentId, String metadata);
}

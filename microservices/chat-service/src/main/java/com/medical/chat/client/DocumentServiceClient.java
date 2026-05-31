package com.medical.chat.client;

import com.medical.chat.dto.DocumentChunkDTO;
import com.medical.chat.dto.DocumentChunkSearchRequestDTO;
import com.medical.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 文档服务 Feign 客户端
 */
@FeignClient(name = "document-service", contextId = "documentChunks", path = "/document")
public interface DocumentServiceClient {
    
    /**
     * 获取所有文档块
     */
    @GetMapping("/chunks/all")
    Result<List<DocumentChunkDTO>> getAllChunks();

    @PostMapping("/chunks/search")
    Result<List<DocumentChunkDTO>> searchChunks(@RequestBody DocumentChunkSearchRequestDTO request);
}

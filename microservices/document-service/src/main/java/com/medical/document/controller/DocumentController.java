package com.medical.document.controller;

import com.medical.common.result.Result;
import com.medical.document.dto.DocumentMetadataUpdateDTO;
import com.medical.document.dto.DocumentChunkSearchRequest;
import com.medical.document.dto.DocumentUploadDTO;
import com.medical.document.entity.DocumentInfo;
import com.medical.document.mapper.DocumentInfoMapper;
import com.medical.document.service.DocumentService;
import com.medical.document.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/document")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final FileStorageService fileStorageService;
    private final DocumentInfoMapper documentInfoMapper;

    private void requireAdmin(String role) {
        if (role == null || !"ADMIN".equals(role)) {
            throw new RuntimeException("无权限：仅管理员可执行该操作");
        }
    }

    @PostMapping("/upload")
    public Result<Map<String, String>> uploadDocument(
            @RequestHeader("X-User-Role") String role,
            @Validated @RequestBody DocumentUploadDTO uploadDTO
    ) {
        try {
            requireAdmin(role);
            String documentId = documentService.processDocument(
                    uploadDTO.getTitle(),
                    uploadDTO.getContent(),
                    uploadDTO.getMetadata() != null ? uploadDTO.getMetadata() : ""
            );
            
            Map<String, String> data = new HashMap<>();
            data.put("documentId", documentId);
            data.put("message", "文档上传并索引成功");
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("文档处理失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload/pdf")
    public Result<Map<String, String>> uploadPdfDocument(
            @RequestHeader("X-User-Role") String role,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "metadata", required = false, defaultValue = "") String metadata
    ) {
        try {
            requireAdmin(role);
            
            // 验证文件大小（限制为10MB）
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.error("文件大小不能超过10MB");
            }
            
            String documentId = documentService.processDocumentFile(file, metadata);
            
            Map<String, String> data = new HashMap<>();
            data.put("documentId", documentId);
            data.put("fileName", file.getOriginalFilename());
            data.put("status", "PROCESSING");
            data.put("message", "PDF文档已上传，正在后台处理中...");
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error("参数错误: " + e.getMessage());
        } catch (Exception e) {
            return Result.error("PDF文档处理失败: " + e.getMessage());
        }
    }

    /**
     * 查询文档处理状态
     */
    @GetMapping("/status/{documentId}")
    public Result<Map<String, Object>> getDocumentStatus(@PathVariable String documentId) {
        try {
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info == null) {
                return Result.error("文档不存在");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("documentId", documentId);
            data.put("status", info.getProcessStatus());
            data.put("chunkCount", info.getChunkCount());
            data.put("errorMessage", info.getErrorMessage());
            data.put("processTime", info.getProcessTime());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询状态失败: " + e.getMessage());
        }
    }

    @GetMapping("/count")
    public Result<Map<String, Integer>> getDocumentCount() {
        try {
            List<?> docs = documentService.listDocuments();
            Map<String, Integer> data = new HashMap<>();
            data.put("count", docs.size());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取文档数量失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<?>> listDocuments(@RequestHeader("X-User-Role") String role) {
        try {
            requireAdmin(role);
            List<?> documents = documentService.listDocuments();
            log.info("=== Controller返回文档列表 ===");
            log.info("文档数量: {}", documents.size());
            if (!documents.isEmpty()) {
                log.info("第一条文档: {}", documents.get(0));
            }
            return Result.success(documents);
        } catch (Exception e) {
            log.error("获取文档列表失败", e);
            return Result.error("获取文档列表失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{documentId}")
    public Result<Map<String, String>> deleteDocument(
            @RequestHeader("X-User-Role") String role,
            @PathVariable String documentId) {
        try {
            requireAdmin(role);
            documentService.deleteDocument(documentId);
            Map<String, String> data = new HashMap<>();
            data.put("message", "删除成功");
            data.put("documentId", documentId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @PutMapping("/{documentId}")
    public Result<Map<String, String>> updateDocument(
            @RequestHeader("X-User-Role") String role,
            @PathVariable String documentId,
            @Validated @RequestBody DocumentUploadDTO uploadDTO
    ) {
        try {
            requireAdmin(role);
            
            // 检查文档是否存在
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info == null) {
                return Result.error("文档不存在");
            }
            
            // 如果是PDF文档，只更新元数据，不需要正文内容
            if (info.getFileName() != null && info.getFileName().toLowerCase().endsWith(".pdf")) {
                documentService.updateDocumentMetadata(
                    documentId,
                    uploadDTO.getTitle(),
                    uploadDTO.getMetadata() != null ? uploadDTO.getMetadata() : ""
                );
                Map<String, String> data = new HashMap<>();
                data.put("documentId", documentId);
                data.put("message", "PDF文档元数据更新成功");
                return Result.success(data);
            } else {
                // 文本文档需要重新处理内容
                String newId = documentService.updateDocument(
                        documentId,
                        uploadDTO.getTitle(),
                        uploadDTO.getContent(),
                        uploadDTO.getMetadata() != null ? uploadDTO.getMetadata() : ""
                );
                Map<String, String> data = new HashMap<>();
                data.put("documentId", newId);
                data.put("message", "文档更新成功");
                return Result.success(data);
            }
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 只更新文档元数据（标题和metadata），不修改内容
     * 适用于PDF文档或只需要修改元数据的场景
     */
    @PutMapping("/{documentId}/metadata")
    public Result<Map<String, String>> updateDocumentMetadata(
            @RequestHeader("X-User-Role") String role,
            @PathVariable String documentId,
            @Validated @RequestBody DocumentMetadataUpdateDTO updateDTO
    ) {
        try {
            requireAdmin(role);
            
            // 检查文档是否存在
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info == null) {
                return Result.error("文档不存在");
            }
            
            // 只更新元数据
            documentService.updateDocumentMetadata(
                documentId,
                updateDTO.getTitle(),
                updateDTO.getMetadata() != null ? updateDTO.getMetadata() : ""
            );
            
            Map<String, String> data = new HashMap<>();
            data.put("documentId", documentId);
            data.put("message", "文档元数据更新成功");
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有文档块（供 RAG 检索使用）
     */
    @GetMapping("/chunks/all")
    public Result<List<?>> getAllChunks() {
        try {
            return Result.success(documentService.getAllChunks());
        } catch (Exception e) {
            return Result.error("获取文档块失败: " + e.getMessage());
        }
    }

    @PostMapping("/chunks/search")
    public Result<List<?>> searchChunks(@Validated @RequestBody DocumentChunkSearchRequest request) {
        try {
            return Result.success(documentService.searchChunks(request));
        } catch (Exception e) {
            return Result.error("检索文档块失败: " + e.getMessage());
        }
    }

    /**
     * 下载原始文件
     */
    @GetMapping("/download/{documentId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String documentId) {
        try {
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info == null || info.getFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = fileStorageService.loadFile(info.getFilePath());
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + 
                            new String(info.getFileName().getBytes("UTF-8"), "ISO-8859-1") + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(info.getFileSize()))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 预览文件（在浏览器中打开）
     */
    @GetMapping("/preview/{documentId}")
    public ResponseEntity<Resource> previewFile(@PathVariable String documentId) {
        try {
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info == null || info.getFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = fileStorageService.loadFile(info.getFilePath());
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + 
                            new String(info.getFileName().getBytes("UTF-8"), "ISO-8859-1") + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

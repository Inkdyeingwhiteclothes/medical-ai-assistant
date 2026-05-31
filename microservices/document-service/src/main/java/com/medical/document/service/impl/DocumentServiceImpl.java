package com.medical.document.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.document.dto.DocumentChunkSearchRequest;
import com.medical.document.entity.DocumentChunk;
import com.medical.document.entity.DocumentInfo;
import com.medical.document.mapper.DocumentChunkMapper;
import com.medical.document.mapper.DocumentInfoMapper;
import com.medical.document.service.AsyncDocumentService;
import com.medical.document.service.DocumentService;
import com.medical.document.service.EmbeddingService;
import com.medical.document.service.FileParserService;
import com.medical.document.service.FileStorageService;
import com.medical.document.service.VectorStoreService;
import com.medical.document.util.TextChunkingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentInfoMapper documentInfoMapper;
    private final DocumentChunkMapper documentChunkMapper;
    private final EmbeddingService embeddingService;
    private final FileParserService fileParserService;
    private final FileStorageService fileStorageService;
    private final AsyncDocumentService asyncDocumentService;
    private final VectorStoreService vectorStoreService;
    private final ObjectMapper objectMapper;

    @Value("${rag.chunk.size:500}")
    private int chunkSize;

    @Value("${rag.chunk.overlap:50}")
    private int chunkOverlap;

    @Override
    @Transactional
    public String processDocument(String title, String content, String metadata) {
        String documentId = UUID.randomUUID().toString();
        log.info("开始处理文档: {}, ID: {}", title, documentId);

        List<String> chunks = chunkText(content, chunkSize, chunkOverlap);
        log.info("文档分块完成，共 {} 块", chunks.size());

        // 批量生成向量
        log.info("开始生成文档向量...");
        List<List<Double>> embeddings = embeddingService.generateEmbeddings(chunks);
        log.info("向量生成完成");

        for (int i = 0; i < chunks.size(); i++) {
            String embeddingJson = null;
            try {
                embeddingJson = objectMapper.writeValueAsString(embeddings.get(i));
            } catch (Exception e) {
                log.error("向量序列化失败", e);
            }
            
            DocumentChunk chunk = DocumentChunk.builder()
                    .documentId(documentId)
                    .title(title)
                    .content(chunks.get(i))
                    .embeddingJson(embeddingJson)
                    .chunkIndex(i)
                    .metadata(metadata)
                    .createTime(LocalDateTime.now())
                    .build();
            documentChunkMapper.insert(chunk);
        }

        vectorStoreService.upsertDocumentChunks(getDocumentChunks(documentId));

        DocumentInfo info = DocumentInfo.builder()
                .documentId(documentId)
                .title(title)
                .metadata(metadata)
                .chunkCount(chunks.size())
                .createTime(LocalDateTime.now())
                .build();
        documentInfoMapper.insert(info);

        log.info("文档处理完成: {}", documentId);
        return documentId;
    }

    @Override
    @Transactional
    public String processDocumentFile(MultipartFile file, String metadata) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            originalFilename = "未命名文档";
        }

        log.info("开始处理PDF文件: {}, 大小: {} bytes", originalFilename, file.getSize());

        // 生成文档ID
        String documentId = UUID.randomUUID().toString();
        
        // 1. 立即保存原始文件到本地
        String filePath;
        try {
            filePath = fileStorageService.saveFile(file, documentId);
            log.info("文件保存成功: {}", filePath);
        } catch (Exception e) {
            log.error("文件保存失败", e);
            throw new RuntimeException("文件保存失败: " + e.getMessage());
        }

        // 2. 使用文件名作为标题（去掉.pdf后缀）
        String title = originalFilename.replaceAll("\\.(pdf|PDF)$", "");
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
        
        // 3. 立即创建document_info记录，状态为PROCESSING
        DocumentInfo info = DocumentInfo.builder()
                .documentId(documentId)
                .title(title)
                .metadata(metadata)
                .filePath(filePath)
                .fileName(originalFilename)
                .fileSize(file.getSize())
                .fileType(fileType)
                .chunkCount(0)
                .processStatus("PROCESSING")
                .createTime(LocalDateTime.now())
                .build();
        documentInfoMapper.insert(info);
        
        log.info("文档记录已创建，状态: PROCESSING, ID: {}", documentId);

        // 4. 异步处理文档（解析、分块、生成向量）
        try {
            asyncDocumentService.processDocumentAsync(file, documentId, metadata);
            log.info("已提交异步处理任务: {}", documentId);
        } catch (Exception e) {
            log.error("提交异步任务失败", e);
            // 更新状态为失败
            info.setProcessStatus("FAILED");
            info.setErrorMessage("提交异步任务失败: " + e.getMessage());
            info.setProcessTime(LocalDateTime.now());
            documentInfoMapper.updateById(info);
        }

        // 5. 立即返回文档ID，不等待处理完成
        return documentId;
    }

    @Override
    public List<String> chunkText(String text, int chunkSize, int overlap) {
        return new ArrayList<>(TextChunkingUtils.chunkByParagraphAndSentence(text, chunkSize, overlap));
    }

    @Override
    public List<DocumentChunk> getDocumentChunks(String documentId) {
        LambdaQueryWrapper<DocumentChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentChunk::getDocumentId, documentId)
               .orderByAsc(DocumentChunk::getChunkIndex);
        return documentChunkMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void deleteDocument(String documentId) {
        // 1. 获取文档信息（包含文件路径）
        DocumentInfo info = documentInfoMapper.selectById(documentId);
        vectorStoreService.deleteByDocumentId(documentId);
        log.info("文档向量库删除已完成: documentId={}", documentId);
        
        // 2. 删除文档块
        LambdaQueryWrapper<DocumentChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentChunk::getDocumentId, documentId);
        documentChunkMapper.delete(wrapper);
        
        // 3. 删除文档信息
        documentInfoMapper.deleteById(documentId);
        
        // 4. 删除原始文件
        if (info != null && info.getFilePath() != null) {
            try {
                fileStorageService.deleteFile(info.getFilePath());
                log.info("删除文档和文件成功: {}", documentId);
            } catch (Exception e) {
                log.error("删除文件失败: {}", info.getFilePath(), e);
                // 文件删除失败不影响数据库删除
            }
        } else {
            log.info("删除文档成功（无关联文件）: {}", documentId);
        }
    }

    @Override
    @Transactional
    public String updateDocument(String documentId, String title, String content, String metadata) {
        deleteDocument(documentId);
        return processDocument(title, content, metadata);
    }
    @Override
    @Transactional
    public void updateDocumentMetadata(String documentId, String title, String metadata) {
        // 只更新document_info表的标题和元数据，不重新处理内容
        DocumentInfo info = documentInfoMapper.selectById(documentId);
        if (info == null) {
            throw new IllegalArgumentException("文档不存在: " + documentId);
        }

        info.setTitle(title);
        info.setMetadata(metadata);
        documentInfoMapper.updateById(info);

        // 同时更新所有chunk的标题和元数据
        LambdaQueryWrapper<DocumentChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentChunk::getDocumentId, documentId);
        List<DocumentChunk> chunks = documentChunkMapper.selectList(wrapper);

        for (DocumentChunk chunk : chunks) {
            chunk.setTitle(title);
            chunk.setMetadata(metadata);
            documentChunkMapper.updateById(chunk);
        }
        vectorStoreService.upsertDocumentChunks(chunks);
        log.info("文档元数据变更后已同步向量库: documentId={}, chunkCount={}", documentId, chunks.size());

        log.info("文档元数据更新完成: {}, 新标题: {}", documentId, title);
    }


    @Override
    public List<DocumentInfo> listDocuments() {
        List<DocumentInfo> result = documentInfoMapper.selectList(null);
        log.info("=== 查询文档列表 ===");
        log.info("查询到的文档数量: {}", result.size());
        if (!result.isEmpty()) {
            log.info("第一条文档详情: {}", result.get(0));
        }
        return result;
    }

    @Override
    public List<DocumentChunk> getAllChunks() {
        return documentChunkMapper.selectList(null);
    }

    @Override
    public List<DocumentChunk> searchChunks(DocumentChunkSearchRequest request) {
        return vectorStoreService.search(
                request.getEmbedding(),
                request.getTopK() == null ? 3 : request.getTopK(),
                request.getMinScore(),
                request.getMetadataFilter()
        );
    }
}

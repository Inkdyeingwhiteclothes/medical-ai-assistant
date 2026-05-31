package com.medical.document.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.document.entity.DocumentChunk;
import com.medical.document.entity.DocumentInfo;
import com.medical.document.mapper.DocumentChunkMapper;
import com.medical.document.mapper.DocumentInfoMapper;
import com.medical.document.service.AsyncDocumentService;
import com.medical.document.service.EmbeddingService;
import com.medical.document.service.FileParserService;
import com.medical.document.service.FileStorageService;
import com.medical.document.service.VectorStoreService;
import com.medical.document.util.TextChunkingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncDocumentServiceImpl implements AsyncDocumentService {

    private final DocumentInfoMapper documentInfoMapper;
    private final DocumentChunkMapper documentChunkMapper;
    private final EmbeddingService embeddingService;
    private final FileParserService fileParserService;
    private final FileStorageService fileStorageService;
    private final VectorStoreService vectorStoreService;
    private final ObjectMapper objectMapper;

    @Value("${rag.chunk.size:500}")
    private int chunkSize;

    @Value("${rag.chunk.overlap:50}")
    private int chunkOverlap;

    @Override
    @Async("documentProcessorExecutor")
    @Transactional
    public void processDocumentAsync(MultipartFile file, String documentId, String metadata) {
        log.info("开始异步处理文档: {}, ID: {}", file.getOriginalFilename(), documentId);
        
        try {
            // 1. 解析PDF文件提取文本
            String content = fileParserService.parsePdf(file);
            
            if (content == null || content.trim().isEmpty()) {
                log.error("PDF文件内容为空: {}", documentId);
                updateDocumentStatus(documentId, "FAILED", "PDF文件内容为空或无法提取文本");
                return;
            }

            String title = file.getOriginalFilename().replaceAll("\\.(pdf|PDF)$", "");
            
            // 2. 文本分块
            List<String> chunks = chunkText(content, chunkSize, chunkOverlap);
            log.info("文档分块完成，共 {} 块", chunks.size());

            // 3. 批量生成向量
            log.info("开始生成文档向量...");
            List<List<Double>> embeddings = embeddingService.generateEmbeddings(chunks);
            log.info("向量生成完成");

            // 4. 保存文档块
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

            vectorStoreService.upsertDocumentChunks(documentChunkMapper.selectList(
                    new LambdaQueryWrapper<DocumentChunk>()
                            .eq(DocumentChunk::getDocumentId, documentId)
                            .orderByAsc(DocumentChunk::getChunkIndex)
            ));
            log.info("文档向量库同步已完成: documentId={}, chunkCount={}", documentId, chunks.size());

            // 5. 更新文档状态为完成，并更新chunk数量
            DocumentInfo info = documentInfoMapper.selectById(documentId);
            if (info != null) {
                info.setProcessStatus("COMPLETED");
                info.setErrorMessage(null);
                info.setProcessTime(LocalDateTime.now());
                info.setChunkCount(chunks.size());
                documentInfoMapper.updateById(info);
            }
            log.info("文档异步处理完成: {}, 共 {} 块", documentId, chunks.size());

        } catch (Exception e) {
            log.error("文档异步处理失败: {}", documentId, e);
            updateDocumentStatus(documentId, "FAILED", e.getMessage());
        }
    }

    private List<String> chunkText(String text, int chunkSize, int overlap) {
        return TextChunkingUtils.chunkByParagraphAndSentence(text, chunkSize, overlap);
    }

    private void updateDocumentStatus(String documentId, String status, String errorMessage) {
        DocumentInfo info = documentInfoMapper.selectById(documentId);
        if (info != null) {
            info.setProcessStatus(status);
            info.setErrorMessage(errorMessage);
            info.setProcessTime(LocalDateTime.now());
            documentInfoMapper.updateById(info);
        }
    }
}

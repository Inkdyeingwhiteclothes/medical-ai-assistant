package com.medical.chat.service.impl;

import com.medical.chat.client.DocumentServiceClient;
import com.medical.chat.dto.DocumentChunkDTO;
import com.medical.chat.dto.DocumentChunkSearchRequestDTO;
import com.medical.chat.dto.RetrievedReferenceDTO;
import com.medical.chat.service.EmbeddingService;
import com.medical.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RAGServiceImplTest {

    private EmbeddingService embeddingService;
    private DocumentServiceClient documentServiceClient;
    private RAGServiceImpl ragService;

    @BeforeEach
    void setUp() {
        embeddingService = mock(EmbeddingService.class);
        documentServiceClient = mock(DocumentServiceClient.class);
        ragService = new RAGServiceImpl(embeddingService, documentServiceClient, new ObjectMapper());
        ReflectionTestUtils.setField(ragService, "ragEnabled", true);
        ReflectionTestUtils.setField(ragService, "topK", 3);
        ReflectionTestUtils.setField(ragService, "minScore", 0.3d);
    }

    @Test
    void shouldUseVectorRetrievalWhenModeIsVector() {
        ReflectionTestUtils.setField(ragService, "retrievalMode", "vector");
        when(embeddingService.generateEmbedding("hello"))
                .thenReturn(Arrays.asList(0.1d, 0.2d));

        DocumentChunkDTO chunk = new DocumentChunkDTO();
        chunk.setId("chunk-1");
        chunk.setDocumentId("doc-1");
        chunk.setTitle("Title");
        chunk.setContent("Content");
        chunk.setChunkIndex(0);
        chunk.setSimilarityScore(0.91d);
        when(documentServiceClient.searchChunks(any(DocumentChunkSearchRequestDTO.class)))
                .thenReturn(Result.success(Collections.singletonList(chunk)));

        List<RetrievedReferenceDTO> references = ragService.retrieveRelevantReferences("hello", "{\"department\":\"cardio\"}");

        assertEquals(1, references.size());
        assertEquals("chunk-1", references.get(0).getChunkId());
        assertEquals(0.91d, references.get(0).getSimilarityScore());
        verify(documentServiceClient, never()).getAllChunks();
    }

    @Test
    void shouldUseLegacyRetrievalWhenModeIsLegacy() {
        ReflectionTestUtils.setField(ragService, "retrievalMode", "legacy");
        when(embeddingService.generateEmbedding("hello"))
                .thenReturn(Arrays.asList(1.0d, 0.0d));

        DocumentChunkDTO chunk = new DocumentChunkDTO();
        chunk.setId("chunk-legacy");
        chunk.setDocumentId("doc-legacy");
        chunk.setTitle("Legacy");
        chunk.setContent("Legacy content");
        chunk.setChunkIndex(1);
        chunk.setMetadata("{\"department\":\"cardio\"}");
        chunk.setEmbeddingJson("[1.0,0.0]");
        when(documentServiceClient.getAllChunks())
                .thenReturn(Result.success(Collections.singletonList(chunk)));

        List<RetrievedReferenceDTO> references = ragService.retrieveRelevantReferences("hello", "{\"department\":\"cardio\"}");

        assertEquals(1, references.size());
        assertEquals("chunk-legacy", references.get(0).getChunkId());
        assertTrue(references.get(0).getSimilarityScore() >= 0.99d);
        verify(documentServiceClient, never()).searchChunks(ArgumentMatchers.any(DocumentChunkSearchRequestDTO.class));
    }

    @Test
    void shouldAppendCitationAppendixWhenAnswerContainsCitations() {
        List<RetrievedReferenceDTO> references = Collections.singletonList(reference(1, "Doc", "doc-1", 2, "Reference content"));

        String normalized = ragService.normalizeAnswerWithCitations("Answer with citation [1].", references);

        assertTrue(normalized.contains("Answer with citation [1]."));
        assertTrue(normalized.contains("参考来源"));
    }

    @Test
    void shouldReplaceTrailingCitationBlockInsteadOfDuplicatingIt() {
        List<RetrievedReferenceDTO> references = Collections.singletonList(reference(1, "Doc", "doc-1", 2, "Reference content"));
        String answer = "Answer with citation [1].\n\n参考来源：\n[1] old appendix";

        String normalized = ragService.normalizeAnswerWithCitations(answer, references);

        assertTrue(normalized.startsWith("Answer with citation [1]."));
        assertEquals(normalized.indexOf("参考来源"), normalized.lastIndexOf("参考来源"));
        assertFalse(normalized.contains("old appendix"));
    }

    @Test
    void shouldRemoveTrailingCitationBlockWhenBodyHasNoCitationIndexes() {
        List<RetrievedReferenceDTO> references = Collections.singletonList(reference(1, "Doc", "doc-1", 2, "Reference content"));
        String answer = "Plain answer without indexes.\n\n参考来源：\n[1] old appendix";

        String normalized = ragService.normalizeAnswerWithCitations(answer, references);

        assertEquals("Plain answer without indexes.", normalized);
    }

    @Test
    void shouldNotStripMidSentenceReferenceText() {
        List<RetrievedReferenceDTO> references = Collections.singletonList(reference(1, "Doc", "doc-1", 2, "Reference content"));
        String answer = "参考资料未直接提及这个结论，但可参考一般建议[1]。";

        String normalized = ragService.normalizeAnswerWithCitations(answer, references);

        assertTrue(normalized.startsWith("参考资料未直接提及这个结论"));
        assertEquals(normalized.indexOf("参考来源"), normalized.lastIndexOf("参考来源"));
    }

    private RetrievedReferenceDTO reference(int index, String title, String documentId, int chunkIndex, String content) {
        return RetrievedReferenceDTO.builder()
                .index(index)
                .title(title)
                .documentId(documentId)
                .chunkIndex(chunkIndex)
                .content(content)
                .build();
    }
}

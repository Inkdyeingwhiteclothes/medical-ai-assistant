package com.medical.document.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medical.document.entity.DocumentChunk;
import com.medical.document.mapper.DocumentChunkMapper;
import com.medical.document.service.VectorBackfillService;
import com.medical.document.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorBackfillServiceImpl implements VectorBackfillService {

    private final DocumentChunkMapper documentChunkMapper;
    private final VectorStoreService vectorStoreService;

    @Override
    public void backfillAll(int batchSize) {
        int pageNo = 1;
        long total = 0L;

        while (true) {
            IPage<DocumentChunk> page = documentChunkMapper.selectPage(new Page<DocumentChunk>(pageNo, batchSize), null);
            List<DocumentChunk> records = page.getRecords();
            if (records == null || records.isEmpty()) {
                break;
            }

            vectorStoreService.upsertDocumentChunks(records);
            total += records.size();
            log.info("Backfilled {} document chunks into vector store", total);

            if (pageNo >= page.getPages()) {
                break;
            }
            pageNo++;
        }

        log.info("Vector backfill completed, total chunks={}", total);
    }
}

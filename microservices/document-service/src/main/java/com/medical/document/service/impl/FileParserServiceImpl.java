package com.medical.document.service.impl;

import com.medical.document.service.FileParserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
public class FileParserServiceImpl implements FileParserService {

    @Override
    public String parsePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("只支持PDF文件格式");
        }

        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            log.info("PDF文件解析成功: {}, 页数: {}, 文本长度: {}", 
                    originalFilename, document.getNumberOfPages(), text.length());
            
            return text.trim();
        } catch (IOException e) {
            log.error("PDF文件解析失败: {}", originalFilename, e);
            throw new RuntimeException("PDF文件解析失败: " + e.getMessage());
        }
    }
}

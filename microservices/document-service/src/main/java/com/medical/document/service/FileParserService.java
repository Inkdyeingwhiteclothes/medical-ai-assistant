package com.medical.document.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileParserService {
    /**
     * 解析PDF文件，提取文本内容
     * @param file PDF文件
     * @return 提取的文本内容
     */
    String parsePdf(MultipartFile file);
}

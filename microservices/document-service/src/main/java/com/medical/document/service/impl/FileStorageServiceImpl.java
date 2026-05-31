package com.medical.document.service.impl;

import com.medical.document.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.base-path:uploads/documents}")
    private String basePath;

    @Override
    public String saveFile(MultipartFile file, String documentId) throws IOException {
        // 创建按日期分类的目录结构: uploads/documents/2024/04/
        LocalDate now = LocalDate.now();
        String yearMonth = now.format(DateTimeFormatter.ofPattern("yyyy/MM"));
        Path directoryPath = Paths.get(basePath, yearMonth);
        
        // 确保目录存在
        Files.createDirectories(directoryPath);
        
        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 使用documentId作为文件名，保留扩展名
        String fileName = documentId + extension;
        Path filePath = directoryPath.resolve(fileName);
        
        // 保存文件
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // 返回相对路径
        String relativePath = yearMonth + "/" + fileName;
        log.info("文件保存成功: {}", relativePath);
        
        return relativePath;
    }

    @Override
    public Resource loadFile(String filePath) throws IOException {
        Path fullPath = getFullPath(filePath);
        Resource resource = new UrlResource(fullPath.toUri());
        
        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new IOException("文件不存在或不可读: " + filePath);
        }
    }

    @Override
    public void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }
        
        Path fullPath = getFullPath(filePath);
        if (Files.exists(fullPath)) {
            Files.delete(fullPath);
            log.info("文件删除成功: {}", filePath);
        } else {
            log.warn("文件不存在，无需删除: {}", filePath);
        }
    }

    @Override
    public Path getFullPath(String filePath) {
        return Paths.get(basePath, filePath);
    }
}

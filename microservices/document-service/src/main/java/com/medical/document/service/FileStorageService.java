package com.medical.document.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface FileStorageService {
    /**
     * 保存文件到本地
     * @param file 上传的文件
     * @param documentId 文档ID
     * @return 文件保存路径
     */
    String saveFile(MultipartFile file, String documentId) throws IOException;
    
    /**
     * 加载文件
     * @param filePath 文件路径
     * @return 文件资源
     */
    Resource loadFile(String filePath) throws IOException;
    
    /**
     * 删除文件
     * @param filePath 文件路径
     */
    void deleteFile(String filePath) throws IOException;
    
    /**
     * 获取文件完整路径
     * @param filePath 相对路径
     * @return 完整路径
     */
    Path getFullPath(String filePath);
}

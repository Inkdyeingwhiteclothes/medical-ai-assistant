# 文件存储方案设计

## 架构设计

### 存储策略
- **原始文件**：保存在本地文件系统（可扩展到OSS）
- **元数据**：保存在数据库（文件名、路径、大小、上传时间等）
- **文本内容**：提取后保存在数据库（用于RAG检索）
- **向量嵌入**：保存在数据库（用于相似度搜索）

### 目录结构
```
uploads/
├── documents/
│   ├── 2024/
│   │   ├── 01/
│   │   │   ├── uuid1.pdf
│   │   │   ├── uuid2.pdf
│   │   └── 02/
│   │       ├── uuid3.pdf
│   └── 2025/
│       └── 04/
│           ├── uuid4.pdf
└── temp/
    └── (临时文件)
```

## 数据库设计

### document_info 表（扩展）
```sql
ALTER TABLE document_info ADD COLUMN file_path VARCHAR(500) COMMENT '原始文件路径';
ALTER TABLE document_info ADD COLUMN file_name VARCHAR(255) COMMENT '原始文件名';
ALTER TABLE document_info ADD COLUMN file_size BIGINT COMMENT '文件大小(字节)';
ALTER TABLE document_info ADD COLUMN file_type VARCHAR(50) COMMENT '文件类型(pdf/docx等)';
ALTER TABLE document_info ADD COLUMN upload_user VARCHAR(100) COMMENT '上传用户';
```

## 功能列表

### 后端功能
1. ✅ 上传PDF文件并保存到本地
2. ✅ 提取文本并生成向量
3. ✅ 保存文件元信息到数据库
4. ✅ 查看文档列表（包含文件信息）
5. ✅ 下载原始文件
6. ✅ 删除文档（同时删除文件和数据库记录）
7. ✅ 预览文档（返回文件流）

### 前端功能
1. ✅ 上传PDF文件
2. ✅ 查看文档列表（显示文件名、大小、上传时间）
3. ✅ 下载原始文件
4. ✅ 删除文档
5. ✅ 预览PDF（可选）

## 实现优势

1. **性能优化**：文件不占用数据库空间
2. **易于管理**：可直接访问文件系统
3. **可扩展**：轻松迁移到OSS（阿里云、AWS S3等）
4. **用户友好**：可下载原始文件
5. **数据完整**：保留原始文件和提取的文本

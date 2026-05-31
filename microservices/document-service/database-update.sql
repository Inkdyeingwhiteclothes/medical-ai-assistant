-- 扩展 document_info 表，添加文件存储相关字段

USE medical_ai;

-- 添加文件存储相关字段
ALTER TABLE document_info 
ADD COLUMN file_path VARCHAR(500) COMMENT '原始文件路径' AFTER metadata,
ADD COLUMN file_name VARCHAR(255) COMMENT '原始文件名' AFTER file_path,
ADD COLUMN file_size BIGINT COMMENT '文件大小(字节)' AFTER file_name,
ADD COLUMN file_type VARCHAR(50) COMMENT '文件类型(pdf/docx等)' AFTER file_size,
ADD COLUMN upload_user VARCHAR(100) COMMENT '上传用户' AFTER file_type;

-- 添加索引
ALTER TABLE document_info ADD INDEX idx_file_name (file_name);
ALTER TABLE document_info ADD INDEX idx_upload_user (upload_user);

-- 查看表结构
DESC document_info;

-- 示例数据
-- INSERT INTO document_info (document_id, title, metadata, file_path, file_name, file_size, file_type, upload_user, chunk_count, create_time)
-- VALUES ('test-uuid', '测试文档', '{}', 'uploads/documents/2024/04/test-uuid.pdf', '医疗指南.pdf', 1024000, 'pdf', 'admin', 10, NOW());

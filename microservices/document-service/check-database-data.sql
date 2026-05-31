-- 检查document_info表的数据完整性
USE medical_ai;

-- 1. 查看表结构
DESC document_info;

-- 2. 查看所有文档数据
SELECT 
    document_id,
    title,
    file_name,
    file_size,
    file_type,
    chunk_count,
    process_status,
    create_time
FROM document_info;

-- 3. 检查是否有空字段
SELECT 
    COUNT(*) as total_docs,
    SUM(CASE WHEN title IS NULL OR title = '' THEN 1 ELSE 0 END) as empty_title,
    SUM(CASE WHEN file_name IS NULL THEN 1 ELSE 0 END) as empty_filename,
    SUM(CASE WHEN file_size IS NULL THEN 1 ELSE 0 END) as empty_filesize,
    SUM(CASE WHEN chunk_count IS NULL THEN 1 ELSE 0 END) as empty_chunkcount,
    SUM(CASE WHEN create_time IS NULL THEN 1 ELSE 0 END) as empty_createtime
FROM document_info;

-- 4. 查看是否有旧数据（没有process_status字段的数据）
SELECT 
    document_id,
    title,
    process_status,
    create_time
FROM document_info
WHERE process_status IS NULL;

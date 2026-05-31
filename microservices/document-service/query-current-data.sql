-- 查询当前document_info表的所有数据
USE medical_ai;

-- 查看所有文档数据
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

-- 如果数据太多，只看前5条
-- SELECT 
--     document_id,
--     title,
--     file_name,
--     file_size,
--     file_type,
--     chunk_count,
--     process_status,
--     create_time
-- FROM document_info
-- LIMIT 5;

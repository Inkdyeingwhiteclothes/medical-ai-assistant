-- 快速修复文档列表显示不全的问题
USE medical_ai;

-- 1. 检查当前数据状态
SELECT '=== 当前数据状态 ===' AS info;
SELECT 
    document_id,
    title,
    file_name,
    file_size,
    process_status,
    chunk_count,
    create_time
FROM document_info;

-- 2. 统计空字段
SELECT '=== 空字段统计 ===' AS info;
SELECT 
    COUNT(*) as total_docs,
    SUM(CASE WHEN title IS NULL OR title = '' THEN 1 ELSE 0 END) as empty_title,
    SUM(CASE WHEN file_name IS NULL THEN 1 ELSE 0 END) as no_file,
    SUM(CASE WHEN process_status IS NULL THEN 1 ELSE 0 END) as no_status,
    SUM(CASE WHEN chunk_count IS NULL OR chunk_count = 0 THEN 1 ELSE 0 END) as no_chunks
FROM document_info;

-- 3. 修复缺少process_status的数据
SELECT '=== 修复process_status ===' AS info;
UPDATE document_info 
SET 
    process_status = 'COMPLETED',
    process_time = create_time
WHERE process_status IS NULL;

-- 4. 修复chunk_count为0的数据（从document_chunk表统计）
SELECT '=== 修复chunk_count ===' AS info;
UPDATE document_info di
SET chunk_count = (
    SELECT COUNT(*) 
    FROM document_chunk dc 
    WHERE dc.document_id = di.document_id
)
WHERE chunk_count IS NULL OR chunk_count = 0;

-- 5. 验证修复结果
SELECT '=== 修复后的数据 ===' AS info;
SELECT 
    document_id,
    title,
    file_name,
    file_size,
    process_status,
    chunk_count,
    create_time
FROM document_info;

-- 6. 最终统计
SELECT '=== 最终统计 ===' AS info;
SELECT 
    COUNT(*) as total_docs,
    SUM(CASE WHEN process_status = 'COMPLETED' THEN 1 ELSE 0 END) as completed,
    SUM(CASE WHEN process_status = 'PROCESSING' THEN 1 ELSE 0 END) as processing,
    SUM(CASE WHEN process_status = 'FAILED' THEN 1 ELSE 0 END) as failed,
    SUM(CASE WHEN file_name IS NOT NULL THEN 1 ELSE 0 END) as pdf_docs,
    SUM(CASE WHEN file_name IS NULL THEN 1 ELSE 0 END) as text_docs
FROM document_info;

SELECT '修复完成！' AS message;

-- 为document_info表添加异步处理状态字段
-- 执行此SQL前请确保已连接到正确的数据库

USE medical_ai;

-- 添加处理状态字段
ALTER TABLE document_info 
ADD COLUMN process_status VARCHAR(20) DEFAULT 'COMPLETED' COMMENT '处理状态: PROCESSING, COMPLETED, FAILED',
ADD COLUMN error_message TEXT COMMENT '错误信息',
ADD COLUMN process_time DATETIME COMMENT '处理完成时间';

-- 为已存在的记录设置默认值
UPDATE document_info 
SET process_status = 'COMPLETED', 
    process_time = create_time 
WHERE process_status IS NULL;

-- 添加索引以提高查询性能
CREATE INDEX idx_process_status ON document_info(process_status);

SELECT '数据库更新完成！已添加异步处理状态字段' AS message;

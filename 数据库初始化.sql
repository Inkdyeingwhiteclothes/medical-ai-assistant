-- 医疗问答AI助手数据库初始化脚本（MySQL 8.0+）
-- 说明：
-- - 该脚本用于“全新环境”一键建库建表
-- - 如你的库里已存在旧表，请先自行备份并评估迁移策略（本脚本不做 DROP）
-- - 默认管理员账号由后端启动时自动初始化：lisi / 123456（BCrypt 每次 hash 不同，不建议 SQL 写死）

-- 建议客户端字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1) 创建数据库
CREATE DATABASE IF NOT EXISTS `medical_ai`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `medical_ai`;

-- 2) 用户表（含角色字段）
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名（唯一）',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `email` VARCHAR(100) NULL COMMENT '邮箱',
  `role` VARCHAR(10) NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  KEY `idx_user_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3) 聊天会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
  `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（UUID）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `title` VARCHAR(100) DEFAULT '新会话' COMMENT '会话标题（首条消息摘要）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`session_id`),
  KEY `idx_chat_session_user_id` (`user_id`),
  KEY `idx_chat_session_update_time` (`update_time`),
  CONSTRAINT `fk_chat_session_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
    ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

-- 4) 聊天消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID',
  `role` VARCHAR(20) NOT NULL COMMENT 'user/assistant',
  `content` LONGTEXT NOT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_chat_message_session_id` (`session_id`),
  KEY `idx_chat_message_create_time` (`create_time`),
  CONSTRAINT `fk_chat_message_session` FOREIGN KEY (`session_id`) REFERENCES `chat_session` (`session_id`)
    ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 5) 用户每日使用次数表（按日累计发送消息次数）
CREATE TABLE IF NOT EXISTS `user_daily_usage` (
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `usage_date` DATE NOT NULL COMMENT '统计日期',
  `count` INT NOT NULL DEFAULT 0 COMMENT '当日使用次数',
  PRIMARY KEY (`user_id`, `usage_date`),
  KEY `idx_user_daily_usage_date` (`usage_date`),
  CONSTRAINT `fk_user_daily_usage_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
    ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户每日使用次数表';

-- 6) RAG 文档摘要表
CREATE TABLE IF NOT EXISTS `document_info` (
  `document_id` VARCHAR(64) NOT NULL COMMENT '文档ID（UUID）',
  `title` VARCHAR(255) NOT NULL,
  `metadata` TEXT,
  `chunk_count` INT,
  `create_time` DATETIME,
  PRIMARY KEY (`document_id`),
  KEY `idx_document_info_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG 文档信息表';

-- 7) RAG 文档块表（embedding 以 JSON 字符串存储；相似度在内存计算）
CREATE TABLE IF NOT EXISTS `document_chunk` (
  `id` VARCHAR(64) NOT NULL COMMENT '块ID（UUID）',
  `document_id` VARCHAR(64) NOT NULL COMMENT '所属文档ID',
  `title` VARCHAR(255),
  `content` LONGTEXT,
  `embedding_json` LONGTEXT COMMENT '向量（JSON 数组）',
  `chunk_index` INT,
  `metadata` TEXT,
  `create_time` DATETIME,
  PRIMARY KEY (`id`),
  KEY `idx_document_chunk_document_id` (`document_id`),
  KEY `idx_document_chunk_chunk_index` (`chunk_index`),
  CONSTRAINT `fk_document_chunk_document` FOREIGN KEY (`document_id`) REFERENCES `document_info` (`document_id`)
    ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG 文档块表';

CREATE TABLE IF NOT EXISTS `prompt_config` (
  `id` BIGINT NOT NULL COMMENT '配置主键，固定为1',
  `base_system_prompt` TEXT NOT NULL COMMENT '基础系统提示词',
  `system_prompt_with_context` TEXT NOT NULL COMMENT '带上下文的系统提示词',
  `medical_disclaimer` TEXT NOT NULL COMMENT '医疗免责声明',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提示词配置表';

INSERT INTO `prompt_config` (`id`, `base_system_prompt`, `system_prompt_with_context`, `medical_disclaimer`)
SELECT 1,
       '你是一名专业的医疗AI助手，请用通俗易懂的语言回答用户的医疗健康问题。',
       '你是一名专业的医疗AI助手，请基于提供的参考资料，用通俗易懂的语言回答用户的医疗健康问题。',
       '注意：你提供的建议仅供参考，不能替代专业医疗诊断。如有严重症状或紧急情况，请及时就医或拨打急救电话。'
WHERE NOT EXISTS (
  SELECT 1 FROM `prompt_config` WHERE `id` = 1
);

ALTER TABLE `prompt_config`
  ADD COLUMN IF NOT EXISTS `few_shot_examples` LONGTEXT NULL COMMENT 'few-shot 示例消息(JSON数组)' AFTER `medical_disclaimer`;

UPDATE `prompt_config`
SET `few_shot_examples` = '[]'
WHERE `few_shot_examples` IS NULL;

SET FOREIGN_KEY_CHECKS = 1;

-- 可选：快速自检
-- SHOW TABLES;

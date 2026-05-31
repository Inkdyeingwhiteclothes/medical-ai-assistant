# 数据库表结构验证

## 表结构对应关系

### 1. document_info 表

**数据库表结构：**
```sql
CREATE TABLE `document_info` (
  `document_id` VARCHAR(64) NOT NULL COMMENT '文档ID（UUID）',
  `title` VARCHAR(255) NOT NULL,
  `metadata` TEXT,
  `chunk_count` INT,
  `create_time` DATETIME,
  PRIMARY KEY (`document_id`),
  KEY `idx_document_info_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**实体类映射：**
```java
@TableName("document_info")
public class DocumentInfo {
    @TableId
    private String documentId;      // document_id
    private String title;            // title
    private String metadata;         // metadata
    private Integer chunkCount;      // chunk_count
    private LocalDateTime createTime; // create_time
}
```

✅ **映射正确** - 所有字段完全对应

---

### 2. document_chunk 表

**数据库表结构：**
```sql
CREATE TABLE `document_chunk` (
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
  CONSTRAINT `fk_document_chunk_document` FOREIGN KEY (`document_id`) 
    REFERENCES `document_info` (`document_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**实体类映射：**
```java
@TableName("document_chunk")
public class DocumentChunk {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;                    // id
    private String documentId;            // document_id
    private String title;                 // title
    private String content;               // content
    
    @TableField(exist = false)
    private List<Double> embedding;       // 内存中使用，不映射到数据库
    
    @TableField("embedding_json")
    private String embeddingJson;         // embedding_json
    
    @TableField(exist = false)
    private Double similarityScore;       // 内存中使用，不映射到数据库
    
    private Integer chunkIndex;           // chunk_index
    private String metadata;              // metadata
    private LocalDateTime createTime;     // create_time
}
```

✅ **映射正确** - 所有字段完全对应

---

## PDF上传功能数据流

### 1. 上传PDF文件
```
POST /api/document/upload/pdf
- file: test.pdf (MultipartFile)
- metadata: {"source":"upload"}
```

### 2. 处理流程

```
1. FileParserService.parsePdf()
   └─> 使用 PDFBox 提取文本
   
2. DocumentService.processDocumentFile()
   └─> 调用 processDocument(title, content, metadata)
   
3. DocumentService.processDocument()
   ├─> 生成 documentId (UUID)
   ├─> 文本分块 chunkText()
   ├─> 生成向量 embeddingService.generateEmbeddings()
   ├─> 保存文档块到 document_chunk 表
   └─> 保存文档信息到 document_info 表
```

### 3. 数据库存储

**document_info 表插入：**
```sql
INSERT INTO document_info (document_id, title, metadata, chunk_count, create_time)
VALUES ('550e8400-...', 'test', '{"source":"upload"}', 5, NOW());
```

**document_chunk 表插入（每个块）：**
```sql
INSERT INTO document_chunk (id, document_id, title, content, embedding_json, chunk_index, metadata, create_time)
VALUES 
  ('uuid-1', '550e8400-...', 'test', '第一块文本...', '[0.123, 0.456, ...]', 0, '{"source":"upload"}', NOW()),
  ('uuid-2', '550e8400-...', 'test', '第二块文本...', '[0.789, 0.012, ...]', 1, '{"source":"upload"}', NOW()),
  ...
```

---

## 外键约束

```sql
CONSTRAINT `fk_document_chunk_document` 
  FOREIGN KEY (`document_id`) 
  REFERENCES `document_info` (`document_id`)
  ON DELETE CASCADE
```

✅ **级联删除** - 删除 document_info 记录时，会自动删除所有关联的 document_chunk 记录

---

## 索引优化

### document_info 表
- **PRIMARY KEY**: `document_id` - 主键索引
- **KEY**: `idx_document_info_create_time` - 按创建时间查询优化

### document_chunk 表
- **PRIMARY KEY**: `id` - 主键索引
- **KEY**: `idx_document_chunk_document_id` - 按文档ID查询优化
- **KEY**: `idx_document_chunk_chunk_index` - 按块索引排序优化

✅ **索引完善** - 支持高效的文档检索和RAG查询

---

## 字段说明

### embedding_json 字段
- **类型**: LONGTEXT
- **用途**: 存储向量嵌入的JSON数组
- **示例**: `[0.123, 0.456, 0.789, ..., 0.321]`
- **维度**: 默认1024维（可配置：64-2048）
- **大小**: 约10-20KB/块（1024维）

### metadata 字段
- **类型**: TEXT
- **用途**: 存储文档元数据
- **格式**: JSON字符串
- **示例**: `{"source":"pdf_upload","category":"medical","author":"张三","uploadTime":"2024-01-01"}`

---

## 数据库初始化

如果数据库还未创建，执行以下步骤：

```bash
# 1. 连接MySQL
mysql -u root -p

# 2. 执行初始化脚本
source 数据库初始化.sql

# 3. 验证表创建
USE medical_ai;
SHOW TABLES;
DESC document_info;
DESC document_chunk;
```

---

## 验证清单

- [x] document_info 表结构与实体类匹配
- [x] document_chunk 表结构与实体类匹配
- [x] 外键约束正确配置
- [x] 索引优化完善
- [x] 字段类型支持PDF文本存储
- [x] embedding_json 字段支持向量存储
- [x] 级联删除配置正确

## 结论

✅ **数据库表结构完全支持PDF上传功能，无需修改！**

现有的 `document_info` 和 `document_chunk` 表结构已经完全满足PDF文档上传、文本提取、分块、向量化和存储的所有需求。

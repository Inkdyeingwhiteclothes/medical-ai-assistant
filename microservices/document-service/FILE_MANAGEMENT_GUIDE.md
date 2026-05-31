# 文件管理功能完整指南

## 功能概述

系统现在支持完整的文件管理功能：
- ✅ 上传PDF文件并保存到本地文件系统
- ✅ 查看文档列表（包含文件信息）
- ✅ 下载原始PDF文件
- ✅ 在浏览器中预览PDF
- ✅ 删除文档（同时删除文件和数据库记录）

## 数据库更新

### 1. 执行SQL更新
```bash
mysql -u root -p < microservices/document-service/database-update.sql
```

或手动执行：
```sql
USE medical_ai;

ALTER TABLE document_info 
ADD COLUMN file_path VARCHAR(500) COMMENT '原始文件路径' AFTER metadata,
ADD COLUMN file_name VARCHAR(255) COMMENT '原始文件名' AFTER file_path,
ADD COLUMN file_size BIGINT COMMENT '文件大小(字节)' AFTER file_name,
ADD COLUMN file_type VARCHAR(50) COMMENT '文件类型(pdf/docx等)' AFTER file_size,
ADD COLUMN upload_user VARCHAR(100) COMMENT '上传用户' AFTER file_type;

ALTER TABLE document_info ADD INDEX idx_file_name (file_name);
ALTER TABLE document_info ADD INDEX idx_upload_user (upload_user);
```

### 2. 验证表结构
```sql
DESC document_info;
```

应该看到新增的字段：
- file_path
- file_name
- file_size
- file_type
- upload_user

## 文件存储结构

### 目录结构
```
uploads/
└── documents/
    ├── 2024/
    │   ├── 01/
    │   │   ├── uuid1.pdf
    │   │   └── uuid2.pdf
    │   └── 04/
    │       ├── uuid3.pdf
    │       └── uuid4.pdf
    └── 2025/
        └── 04/
            └── uuid5.pdf
```

### 文件命名规则
- 使用文档ID作为文件名
- 保留原始文件扩展名
- 按年月分类存储
- 示例：`uploads/documents/2024/04/550e8400-e29b-41d4-a716-446655440000.pdf`

## API接口

### 1. 上传PDF文件
```http
POST /api/document/upload/pdf
Content-Type: multipart/form-data
X-User-Role: ADMIN
Authorization: Bearer <token>

FormData:
- file: PDF文件
- metadata: 元数据（可选）
```

**响应：**
```json
{
  "code": 200,
  "data": {
    "documentId": "550e8400-...",
    "fileName": "医疗指南.pdf",
    "message": "PDF文档上传并索引成功"
  }
}
```

### 2. 查看文档列表
```http
GET /api/document/list
X-User-Role: ADMIN
Authorization: Bearer <token>
```

**响应：**
```json
{
  "code": 200,
  "data": [
    {
      "documentId": "550e8400-...",
      "title": "医疗指南",
      "fileName": "医疗指南.pdf",
      "fileSize": 1024000,
      "fileType": "pdf",
      "filePath": "2024/04/550e8400-....pdf",
      "chunkCount": 10,
      "createTime": "2024-04-14 20:00:00"
    }
  ]
}
```

### 3. 下载文件
```http
GET /api/document/download/{documentId}
Authorization: Bearer <token>
```

**响应：**
- Content-Type: application/pdf
- Content-Disposition: attachment; filename="医疗指南.pdf"
- 文件二进制流

### 4. 预览文件
```http
GET /api/document/preview/{documentId}
Authorization: Bearer <token>
```

**响应：**
- Content-Type: application/pdf
- Content-Disposition: inline; filename="医疗指南.pdf"
- 文件二进制流（在浏览器中打开）

### 5. 删除文档
```http
DELETE /api/document/{documentId}
X-User-Role: ADMIN
Authorization: Bearer <token>
```

**响应：**
```json
{
  "code": 200,
  "data": {
    "message": "删除成功",
    "documentId": "550e8400-..."
  }
}
```

**注意：** 删除文档会同时删除：
- 数据库中的文档信息
- 数据库中的文档块
- 本地文件系统中的原始文件

## 前端功能

### 文档列表显示

| 列名 | 说明 | 示例 |
|------|------|------|
| 文档ID | UUID | 550e8400-... |
| 标题 | 文档标题 | 医疗指南 |
| 文件名 | 原始文件名 | 医疗指南.pdf |
| 大小 | 文件大小 | 2.5 MB |
| 块数 | 分块数量 | 10 |
| 创建时间 | 上传时间 | 2024-04-14 20:00:00 |
| 操作 | 按钮 | 下载、预览、编辑、删除 |

### 操作按钮

1. **下载按钮**
   - 点击后下载原始PDF文件
   - 文件名保持原始名称
   - 浏览器自动保存到下载目录

2. **预览按钮**
   - 在新标签页中打开PDF
   - 可以直接在浏览器中查看
   - 支持浏览器内置PDF阅读器

3. **编辑按钮**
   - 编辑文档内容（重新上传文本）
   - 保留原始文件

4. **删除按钮**
   - 删除文档和原始文件
   - 需要确认操作
   - 不可恢复

## 配置说明

### application.yml
```yaml
# 文件上传存储路径
file:
  upload:
    base-path: uploads/documents  # 可以修改为其他路径
```

### 路径配置选项

**本地存储：**
```yaml
file:
  upload:
    base-path: D:/uploads/documents  # Windows绝对路径
    # 或
    base-path: /var/uploads/documents  # Linux绝对路径
```

**相对路径：**
```yaml
file:
  upload:
    base-path: uploads/documents  # 相对于项目根目录
```

## 使用流程

### 1. 上传文档

**前端操作：**
1. 登录管理员账号
2. 进入"管理员 - 知识文档上传"页面
3. 点击或拖拽上传PDF文件
4. 等待上传完成

**后端处理：**
1. 接收文件
2. 生成文档ID
3. 保存文件到本地（按日期分类）
4. 提取PDF文本
5. 文本分块
6. 生成向量嵌入
7. 保存到数据库
8. 返回文档ID

### 2. 查看文档列表

**前端显示：**
- 文档ID（可复制）
- 标题
- 文件名
- 文件大小（自动格式化）
- 分块数量
- 创建时间
- 操作按钮

### 3. 下载文档

**操作步骤：**
1. 在文档列表中找到目标文档
2. 点击"下载"按钮
3. 浏览器自动下载文件
4. 文件保存到默认下载目录

### 4. 预览文档

**操作步骤：**
1. 在文档列表中找到目标文档
2. 点击"预览"按钮
3. 新标签页打开PDF
4. 使用浏览器PDF阅读器查看

### 5. 删除文档

**操作步骤：**
1. 在文档列表中找到目标文档
2. 点击"删除"按钮
3. 系统自动删除：
   - 数据库记录
   - 文档块
   - 原始文件

## 文件大小格式化

系统自动格式化文件大小显示：
- < 1KB: 显示字节数（如：512 B）
- < 1MB: 显示KB（如：256.50 KB）
- >= 1MB: 显示MB（如：2.50 MB）

## 安全考虑

### 1. 权限控制
- 上传：仅管理员
- 下载：所有登录用户
- 预览：所有登录用户
- 删除：仅管理员

### 2. 文件验证
- 文件类型检查（仅PDF）
- 文件大小限制（10MB）
- 文件名安全处理

### 3. 路径安全
- 使用UUID作为文件名
- 防止路径遍历攻击
- 文件存储在指定目录

## 性能优化

### 1. 文件存储
- 按日期分类，避免单目录文件过多
- 使用UUID命名，避免文件名冲突
- 支持扩展到OSS

### 2. 下载优化
- 使用流式传输
- 设置正确的Content-Type
- 支持断点续传（可扩展）

### 3. 预览优化
- 浏览器缓存
- CDN加速（可扩展）

## 故障排查

### 问题1：文件上传后找不到
**检查：**
```bash
# 检查文件是否存在
ls -la uploads/documents/2024/04/

# 检查数据库记录
SELECT * FROM document_info WHERE document_id = 'xxx';
```

### 问题2：下载失败
**检查：**
1. 文件路径是否正确
2. 文件是否存在
3. 文件权限是否正确
4. 网络连接是否正常

### 问题3：预览无法打开
**检查：**
1. 浏览器是否支持PDF预览
2. 文件是否损坏
3. Content-Type是否正确

### 问题4：删除后文件还在
**检查：**
1. 查看日志确认删除操作
2. 检查文件权限
3. 手动删除残留文件

## 扩展功能

### 1. 支持更多文件类型
```java
// 添加Word文档支持
if (fileName.endsWith(".docx")) {
    content = parseWord(file);
}
```

### 2. 迁移到OSS
```java
// 使用阿里云OSS
@Service
public class OssFileStorageService implements FileStorageService {
    @Override
    public String saveFile(MultipartFile file, String documentId) {
        // 上传到OSS
        ossClient.putObject(bucketName, key, file.getInputStream());
        return ossUrl;
    }
}
```

### 3. 添加文件压缩
```java
// 压缩大文件
if (file.getSize() > 5 * 1024 * 1024) {
    compressFile(file);
}
```

### 4. 添加文件加密
```java
// 加密敏感文件
if (isSensitive) {
    encryptFile(file);
}
```

## 测试清单

- [ ] 上传PDF文件
- [ ] 查看文档列表
- [ ] 下载文件
- [ ] 预览文件
- [ ] 删除文档
- [ ] 文件大小显示正确
- [ ] 文件名显示正确
- [ ] 多个文件上传
- [ ] 大文件上传（接近10MB）
- [ ] 并发上传测试

## 完成状态

✅ 数据库表结构已扩展
✅ 文件存储服务已实现
✅ 上传功能已完善
✅ 下载功能已实现
✅ 预览功能已实现
✅ 删除功能已完善
✅ 前端界面已更新
✅ API接口已完善

**现在可以完整管理上传的PDF文件了！**

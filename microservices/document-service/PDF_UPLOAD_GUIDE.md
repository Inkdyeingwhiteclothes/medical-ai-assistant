# PDF文档上传功能使用指南

## 功能概述

document-service 现在支持直接上传PDF文件，系统会自动：
1. 解析PDF文件提取文本内容
2. 将文本分块（默认每块500字符，重叠50字符）
3. 为每个文本块生成向量嵌入（使用阿里云 DashScope Embedding API）
4. 存储到数据库中供RAG检索使用

## API接口

### 1. 上传PDF文件

**接口地址：** `POST /api/document/upload/pdf`

**请求方式：** `multipart/form-data`

**请求头：**
- `X-User-Role: ADMIN` （必须是管理员权限）
- `Authorization: Bearer <token>` （JWT令牌）

**请求参数：**
- `file` (必填): PDF文件，最大10MB
- `metadata` (可选): 文档元数据，JSON字符串格式

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "documentId": "550e8400-e29b-41d4-a716-446655440000",
    "fileName": "医疗指南.pdf",
    "message": "PDF文档上传并索引成功"
  }
}
```

### 2. 原有文本上传接口（保留）

**接口地址：** `POST /api/document/upload`

**请求方式：** `application/json`

**请求体：**
```json
{
  "title": "文档标题",
  "content": "文档内容...",
  "metadata": "元数据"
}
```

## 使用示例

### cURL 示例

```bash
curl -X POST http://localhost:8080/api/document/upload/pdf \
  -H "X-User-Role: ADMIN" \
  -H "Authorization: Bearer your-jwt-token" \
  -F "file=@/path/to/your/document.pdf" \
  -F "metadata={\"source\":\"manual_upload\",\"category\":\"medical\"}"
```

### JavaScript 示例

```javascript
const formData = new FormData();
formData.append('file', pdfFile);
formData.append('metadata', JSON.stringify({
  source: 'web_upload',
  category: 'medical'
}));

const response = await fetch('http://localhost:8080/api/document/upload/pdf', {
  method: 'POST',
  headers: {
    'X-User-Role': 'ADMIN',
    'Authorization': `Bearer ${token}`
  },
  body: formData
});

const result = await response.json();
console.log(result);
```

### Python 示例

```python
import requests

url = 'http://localhost:8080/api/document/upload/pdf'
headers = {
    'X-User-Role': 'ADMIN',
    'Authorization': f'Bearer {token}'
}

files = {
    'file': open('document.pdf', 'rb')
}
data = {
    'metadata': '{"source":"python_upload","category":"medical"}'
}

response = requests.post(url, headers=headers, files=files, data=data)
print(response.json())
```

## 配置说明

### 文件大小限制

在 `document-service.yaml` 中配置：

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB      # 单个文件最大大小
      max-request-size: 10MB   # 整个请求最大大小
```

### 文本分块配置

```yaml
rag:
  chunk:
    size: 500      # 每块字符数
    overlap: 50    # 块之间重叠字符数
```

### Embedding配置

```yaml
ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-api-key
    model: text-embedding-v4
    dimension: 1024
```

## 技术实现

### 依赖库

使用 Apache PDFBox 2.0.29 进行PDF解析：

```xml
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>2.0.29</version>
</dependency>
```

### 核心流程

1. **文件验证**：检查文件格式、大小
2. **PDF解析**：使用PDFBox提取文本
3. **文本分块**：按配置的大小和重叠度分块
4. **向量生成**：调用阿里云API生成embeddings
5. **数据存储**：保存到MySQL数据库

## 注意事项

1. **权限要求**：只有管理员（ADMIN）可以上传文档
2. **文件格式**：目前只支持PDF格式
3. **文件大小**：默认限制10MB，可在配置中调整
4. **文本提取**：某些扫描版PDF可能无法提取文本，需要OCR处理
5. **中文支持**：PDFBox对中文PDF支持良好
6. **性能考虑**：大文件处理可能需要较长时间

## 错误处理

常见错误及解决方案：

| 错误信息 | 原因 | 解决方案 |
|---------|------|---------|
| 文件大小不能超过10MB | 文件过大 | 压缩PDF或调整配置 |
| 只支持PDF文件格式 | 文件格式错误 | 确保上传.pdf文件 |
| PDF文件内容为空 | 扫描版PDF | 使用OCR工具转换 |
| 无权限：仅管理员可执行该操作 | 非管理员用户 | 使用管理员账号 |

## 后续扩展

可以考虑添加：
- 支持更多文档格式（Word、TXT、Markdown等）
- OCR支持（处理扫描版PDF）
- 批量上传
- 文件预览
- 上传进度显示
- 异步处理大文件

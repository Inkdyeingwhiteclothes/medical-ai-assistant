# PDF上传功能快速启动

## 1. 重新构建项目

由于添加了新的依赖（Apache PDFBox），需要重新构建项目：

```bash
# 在 microservices 目录下执行
cd microservices

# 清理并重新构建
mvn clean install -DskipTests

# 或者只构建 document-service
cd document-service
mvn clean install -DskipTests
```

## 2. 启动服务

确保以下服务已启动：

```bash
# 1. 启动 MySQL 数据库
# 2. 启动 Redis
# 3. 启动 Nacos（如果使用）

# 4. 启动 document-service
cd document-service
mvn spring-boot:run
```

或使用已有的启动脚本：

```bash
# Windows
start-all.bat

# Linux/Mac
./start-all.sh
```

## 3. 验证服务

访问 http://localhost:8083/actuator/health 检查服务状态

## 4. 测试PDF上传

### 方式1：使用 cURL

```bash
# 替换 YOUR_TOKEN 为实际的JWT token
curl -X POST http://localhost:8080/api/document/upload/pdf \
  -H "X-User-Role: ADMIN" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -F "file=@test.pdf" \
  -F "metadata={\"source\":\"test\"}"
```

### 方式2：使用 HTTP 文件

在项目根目录有 `test-pdf-upload.http` 文件，可以使用 IntelliJ IDEA 或 VS Code 的 REST Client 插件直接测试。

### 方式3：使用 Postman

1. 创建 POST 请求：`http://localhost:8080/api/document/upload/pdf`
2. 添加 Headers：
   - `X-User-Role: ADMIN`
   - `Authorization: Bearer YOUR_TOKEN`
3. 在 Body 选择 form-data：
   - Key: `file`, Type: File, Value: 选择PDF文件
   - Key: `metadata`, Type: Text, Value: `{"source":"postman"}`

## 5. 查看结果

上传成功后，系统会返回 documentId，可以通过以下接口查看：

```bash
# 查看文档列表
curl http://localhost:8080/api/document/list \
  -H "X-User-Role: ADMIN" \
  -H "Authorization: Bearer YOUR_TOKEN"

# 查看所有文档块
curl http://localhost:8080/api/document/chunks/all \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 6. 常见问题

### Q: 构建失败，提示找不到 pdfbox 依赖
A: 检查网络连接，Maven 会自动从中央仓库下载。如果使用国内网络，建议配置阿里云镜像。

### Q: 上传PDF后提示"PDF文件内容为空"
A: 可能是扫描版PDF，需要OCR处理。建议使用包含文本层的PDF。

### Q: 文件大小超过限制
A: 修改 `document-service.yaml` 中的 `spring.servlet.multipart.max-file-size` 配置。

### Q: 权限错误
A: 确保使用管理员账号登录，且请求头包含 `X-User-Role: ADMIN`。

## 7. 配置调整

如需调整配置，编辑 `microservices/nacos/configs/document-service.yaml`：

```yaml
# 文件上传大小限制
spring:
  servlet:
    multipart:
      max-file-size: 20MB  # 调整为20MB

# 文本分块配置
rag:
  chunk:
    size: 1000    # 增大块大小
    overlap: 100  # 增大重叠
```

修改后重启服务即可生效。

## 8. 日志查看

查看 document-service 的日志，了解PDF处理详情：

```bash
# 日志会显示：
# - PDF文件名和大小
# - 解析的页数和文本长度
# - 分块数量
# - 向量生成进度
```

## 9. 下一步

- 集成到前端界面
- 添加文件上传进度显示
- 支持更多文档格式（Word、TXT等）
- 添加OCR支持处理扫描版PDF

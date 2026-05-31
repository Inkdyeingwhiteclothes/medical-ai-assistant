# Nacos配置中心 - 文件上传大小配置指南

## 访问Nacos控制台

1. 启动Nacos服务器
2. 访问：http://localhost:8848/nacos
3. 登录账号：
   - 用户名：`nacos`
   - 密码：`nacos`

## 配置步骤

### 方式1：通过Nacos控制台手动配置

#### 1. 配置 document-service

**步骤：**
1. 点击左侧菜单 "配置管理" → "配置列表"
2. 找到 `document-service.yaml` 配置
3. 点击 "编辑" 按钮
4. 在配置内容中添加或修改以下内容：

```yaml
server:
  port: 8083

spring:
  application:
    name: document-service
  
  # 数据源配置从 application-common.yaml 继承
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
  
  # 文件上传配置 ⭐ 重点添加这部分
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB

# AI Embedding 配置
ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here
    model: text-embedding-v4
    dimension: 1024
    fallback:
      enabled: true

# RAG 配置
rag:
  chunk:
    size: 500
    overlap: 50

# 日志配置
logging:
  level:
    com.medical.document: DEBUG
```

5. 点击 "发布" 按钮
6. 确认发布

#### 2. 配置 gateway-service

**步骤：**
1. 在配置列表中找到 `gateway-service.yaml`
2. 点击 "编辑" 按钮
3. 添加或修改以下内容：

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  
  # 文件上传配置 ⭐ 重点添加这部分
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB
  
  # 编解码配置
  codec:
    max-in-memory-size: 10MB
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      
      # HTTP客户端配置
      httpclient:
        max-header-size: 10MB
      
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/user/**
          filters:
            - StripPrefix=1
        
        - id: chat-service
          uri: lb://chat-service
          predicates:
            - Path=/api/chat/**
          filters:
            - StripPrefix=1
            - AuthFilter
        
        - id: document-service
          uri: lb://document-service
          predicates:
            - Path=/api/document/**
          filters:
            - StripPrefix=1
            - AuthFilter
        
        # ... 其他路由配置
      
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "*"
            allowed-methods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowed-headers: "*"
            allow-credentials: false

jwt:
  secret: medical-ai-assistant-secret-key-change-in-production-1234567890123456
```

4. 点击 "发布" 按钮
5. 确认发布

### 方式2：通过配置文件导入

#### 1. 准备配置文件

创建或更新本地配置文件：

**document-service.yaml**
```yaml
# 完整内容见上方
```

**gateway-service.yaml**
```yaml
# 完整内容见上方
```

#### 2. 导入到Nacos

**方式A：通过控制台导入**
1. 进入 "配置管理" → "配置列表"
2. 点击右上角 "导入配置"
3. 选择配置文件
4. 选择命名空间（如果有）
5. 点击 "上传" 按钮

**方式B：使用脚本导入**
```bash
cd microservices/nacos

# Linux/Mac
./import-nacos-config.sh

# Windows
import-nacos-config.bat
```

## 配置详解

### 关键配置项

#### 1. max-file-size
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
```
- **作用**：限制单个上传文件的最大大小
- **默认值**：1MB
- **推荐值**：10MB
- **可选值**：1MB, 5MB, 10MB, 20MB, 50MB, 100MB

#### 2. max-request-size
```yaml
spring:
  servlet:
    multipart:
      max-request-size: 10MB
```
- **作用**：限制整个HTTP请求的最大大小
- **默认值**：10MB
- **推荐值**：与max-file-size相同或更大
- **说明**：包括所有文件和表单数据的总大小

#### 3. max-in-memory-size（网关专用）
```yaml
spring:
  codec:
    max-in-memory-size: 10MB
```
- **作用**：内存中缓存的最大数据量
- **默认值**：256KB
- **推荐值**：与max-file-size相同
- **说明**：超过此大小会写入磁盘临时文件

## 配置生效

### 1. 动态刷新（推荐）

Nacos支持配置动态刷新，修改配置后：

1. **自动刷新**：如果服务配置了 `@RefreshScope`，配置会自动刷新
2. **手动刷新**：重启相关服务

```bash
# 重启document-service
cd microservices/document-service
mvn spring-boot:run

# 重启gateway-service
cd microservices/gateway-service
mvn spring-boot:run
```

### 2. 验证配置是否生效

#### 方法1：查看服务日志

启动服务后，查看日志输出：

```
2024-01-01 10:00:00.000  INFO --- [main] o.s.b.w.e.t.TomcatWebServer
: Tomcat initialized with port(s): 8083 (http)

2024-01-01 10:00:01.000  INFO --- [main] c.m.d.DocumentServiceApplication
: The following profiles are active: dev

2024-01-01 10:00:02.000  INFO --- [main] o.s.b.a.w.s.WelcomePageHandlerMapping
: Adding welcome page: class path resource [static/index.html]

2024-01-01 10:00:03.000  INFO --- [main] o.s.b.w.e.t.TomcatWebServer
: Tomcat started on port(s): 8083 (http)

# 查找配置加载信息
spring.servlet.multipart.max-file-size=10485760  # 10MB = 10485760 bytes
spring.servlet.multipart.max-request-size=10485760
```

#### 方法2：通过Actuator端点

如果启用了Actuator，可以查看配置：

```bash
# 查看所有配置
curl http://localhost:8083/actuator/env | grep multipart

# 查看特定配置
curl http://localhost:8083/actuator/configprops | grep multipart
```

#### 方法3：测试上传

```bash
# 上传小文件（应该成功）
curl -X POST http://localhost:8080/api/document/upload/pdf \
  -H "X-User-Role: ADMIN" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -F "file=@test-1mb.pdf"

# 上传大文件（应该成功）
curl -X POST http://localhost:8080/api/document/upload/pdf \
  -H "X-User-Role: ADMIN" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -F "file=@test-8mb.pdf"
```

## Nacos配置管理最佳实践

### 1. 配置分组

建议按环境分组：

- **Group**: `DEV` - 开发环境
- **Group**: `TEST` - 测试环境
- **Group**: `PROD` - 生产环境

### 2. 配置命名规范

```
服务名.yaml          # 服务专属配置
application-common.yaml  # 公共配置
```

### 3. 配置优先级

```
Nacos配置 > application.yml > application-default.yml
```

### 4. 配置版本管理

Nacos自动保存配置历史，可以：
1. 查看历史版本
2. 对比版本差异
3. 回滚到历史版本

### 5. 配置监听

在代码中监听配置变化：

```java
@RefreshScope
@RestController
public class DocumentController {
    
    @Value("${spring.servlet.multipart.max-file-size}")
    private String maxFileSize;
    
    @GetMapping("/config/max-file-size")
    public String getMaxFileSize() {
        return maxFileSize;
    }
}
```

## 不同环境的配置

### 开发环境（DEV）
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

### 测试环境（TEST）
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 20MB
      max-request-size: 20MB
```

### 生产环境（PROD）
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB
```

## 故障排查

### 问题1：配置不生效

**检查清单：**
- [ ] 确认Nacos服务正常运行
- [ ] 确认服务已连接到Nacos
- [ ] 确认配置的Data ID和Group正确
- [ ] 确认配置格式正确（YAML缩进）
- [ ] 确认服务已重启
- [ ] 查看服务启动日志

**解决方案：**
```bash
# 1. 检查Nacos连接
curl http://localhost:8848/nacos/v1/cs/configs?dataId=document-service.yaml&group=DEFAULT_GROUP

# 2. 查看服务日志
tail -f logs/document-service.log | grep multipart

# 3. 重启服务
./stop-all.sh && ./start-all.sh
```

### 问题2：配置冲突

**原因：**
- 本地application.yml配置优先级更高
- 多个配置源存在冲突

**解决方案：**
1. 删除本地application.yml中的multipart配置
2. 只在Nacos中配置
3. 或者使用profile区分环境

### 问题3：配置格式错误

**常见错误：**
```yaml
# ❌ 错误：使用Tab缩进
spring:
	servlet:
		multipart:
			max-file-size: 10MB

# ✅ 正确：使用空格缩进
spring:
  servlet:
    multipart:
      max-file-size: 10MB
```

## 配置模板

### 完整的document-service.yaml模板

```yaml
server:
  port: 8083

spring:
  application:
    name: document-service
  
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
  
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB
      file-size-threshold: 0
      location: ${java.io.tmpdir}

ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: ${ai.embedding.api.key}
    model: text-embedding-v4
    dimension: 1024
    fallback:
      enabled: true

rag:
  chunk:
    size: 500
    overlap: 50

logging:
  level:
    com.medical.document: DEBUG
    org.springframework.web.multipart: DEBUG
```

### 完整的gateway-service.yaml模板

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB
  
  codec:
    max-in-memory-size: 10MB
  
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      
      httpclient:
        max-header-size: 10MB
        connect-timeout: 30000
        response-timeout: 30s
      
      routes:
        - id: document-service
          uri: lb://document-service
          predicates:
            - Path=/api/document/**
          filters:
            - StripPrefix=1
            - AuthFilter
      
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "*"
            allowed-methods: "*"
            allowed-headers: "*"
            allow-credentials: false

jwt:
  secret: ${jwt.secret}

logging:
  level:
    org.springframework.cloud.gateway: DEBUG
```

## 快速操作指南

### 1. 登录Nacos
```
URL: http://localhost:8848/nacos
用户名: nacos
密码: nacos
```

### 2. 编辑配置
```
配置管理 → 配置列表 → 找到配置 → 编辑 → 添加multipart配置 → 发布
```

### 3. 重启服务
```bash
cd microservices
./stop-all.sh
./start-all.sh
```

### 4. 测试上传
```
前端: http://localhost:5173/admin/document
上传一个5-10MB的PDF文件
```

## 完成检查清单

- [ ] 已登录Nacos控制台
- [ ] 已编辑document-service.yaml配置
- [ ] 已编辑gateway-service.yaml配置
- [ ] 已发布配置
- [ ] 已重启document-service
- [ ] 已重启gateway-service
- [ ] 已测试上传小文件（成功）
- [ ] 已测试上传大文件（成功）
- [ ] 已测试上传超大文件（失败并有友好提示）

## 技术支持

如有问题，请查看：
- Nacos官方文档：https://nacos.io/zh-cn/docs/quick-start.html
- Spring Cloud Alibaba文档：https://spring-cloud-alibaba-group.github.io/
- 项目配置文档：`microservices/nacos/NACOS_CONFIG_GUIDE.md`

**配置完成后，即可上传最大10MB的PDF文件！**

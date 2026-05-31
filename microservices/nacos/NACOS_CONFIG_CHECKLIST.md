# Nacos配置上传清单

## 必需配置文件

你需要在Nacos中配置以下文件：

### 1. application-common.yaml ⭐ 必需
**Data ID:** `application-common.yaml`  
**Group:** `DEFAULT_GROUP`  
**配置格式:** `YAML`

```yaml
# 公共配置 - 所有服务共享
spring:
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8

# MyBatis-Plus 公共配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted

# 数据库公共配置（各服务可覆盖）
datasource:
  driver-class-name: com.mysql.cj.jdbc.Driver
  url: jdbc:mysql://localhost:3306/medical_ai?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
  username: root
  password: your-database-password

# JWT 公共配置
jwt:
  secret: your-jwt-secret-key-here-please-change-in-production
  expiration: 604800000
```

### 2. document-service.yaml ⭐ 必需
**Data ID:** `document-service.yaml`  
**Group:** `DEFAULT_GROUP`  
**配置格式:** `YAML`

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
  
  # 文件上传配置 ⭐ 重要
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB

# AI Embedding 配置
ai:
  embedding:
    api:
      # 阿里云 DashScope Embedding API（OpenAI 兼容接口）
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here
    # 推荐使用 text-embedding-v4（性能最强，支持100+语种）
    model: text-embedding-v4
    # 向量维度（可选：2048, 1536, 1024, 768, 512, 256, 128, 64，默认1024）
    dimension: 1024
    fallback:
      enabled: true

# RAG 配置
rag:
  chunk:
    size: 500
    overlap: 50

# 文件存储配置 ⭐ 新增
file:
  upload:
    base-path: uploads/documents

# 日志配置
logging:
  level:
    com.medical.document: DEBUG
```

### 3. gateway-service.yaml ⭐ 必需
**Data ID:** `gateway-service.yaml`  
**Group:** `DEFAULT_GROUP`  
**配置格式:** `YAML`

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  
  # 文件上传配置（网关层）⭐ 重要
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
        connect-timeout: 30000
        response-timeout: 30s
      
      routes:
        # 用户服务路由
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/user/**
          filters:
            - StripPrefix=1
        
        # 聊天服务路由
        - id: chat-service
          uri: lb://chat-service
          predicates:
            - Path=/api/chat/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
        
        # 文档服务路由
        - id: document-service
          uri: lb://document-service
          predicates:
            - Path=/api/document/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
        
        # 管理员用户管理路由
        - id: admin-user-service
          uri: lb://user-service
          predicates:
            - Path=/api/admin/user/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
        
        # 使用统计路由
        - id: usage-service
          uri: lb://chat-service
          predicates:
            - Path=/api/usage/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
      
      # 全局 CORS 配置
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
            max-age: 3600

# 日志配置
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    com.medical.gateway: DEBUG
```

### 4. user-service.yaml（可选）
**Data ID:** `user-service.yaml`  
**Group:** `DEFAULT_GROUP`  
**配置格式:** `YAML`

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}

logging:
  level:
    com.medical.user: DEBUG
```

### 5. chat-service.yaml（可选）
**Data ID:** `chat-service.yaml`  
**Group:** `DEFAULT_GROUP`  
**配置格式:** `YAML`

```yaml
server:
  port: 8082

spring:
  application:
    name: chat-service
  
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}

# AI 配置
ai:
  api:
    url: https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions
    key: your-dashscope-api-key-here
  model: qwen-plus

logging:
  level:
    com.medical.chat: DEBUG
```

## 上传方式

### 方式1：通过Nacos控制台手动上传（推荐）

#### 步骤：
1. **登录Nacos控制台**
   ```
   URL: http://localhost:8848/nacos
   用户名: nacos
   密码: nacos
   ```

2. **进入配置管理**
   - 点击左侧菜单 "配置管理" → "配置列表"

3. **创建/编辑配置**
   - 点击右上角 "+" 按钮（新建）
   - 或找到已有配置点击 "编辑"

4. **填写配置信息**
   - **Data ID**: `application-common.yaml`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: `YAML`
   - **配置内容**: 复制上面对应的YAML内容

5. **发布配置**
   - 点击 "发布" 按钮
   - 确认发布

6. **重复步骤3-5**
   - 依次创建其他配置文件

### 方式2：使用脚本批量导入

#### 准备工作：
确保 `microservices/nacos/configs/` 目录下有以下文件：
- `application-common.yaml`
- `document-service.yaml`
- `gateway-service.yaml`
- `user-service.yaml`
- `chat-service.yaml`

#### 执行导入：
```bash
cd microservices/nacos

# Windows
import-nacos-config.bat

# Linux/Mac
./import-nacos-config.sh
```

### 方式3：使用Nacos API导入

```bash
# 导入 application-common.yaml
curl -X POST "http://localhost:8848/nacos/v1/cs/configs" \
  -d "dataId=application-common.yaml" \
  -d "group=DEFAULT_GROUP" \
  -d "content=$(cat microservices/nacos/configs/application-common.yaml)"

# 导入 document-service.yaml
curl -X POST "http://localhost:8848/nacos/v1/cs/configs" \
  -d "dataId=document-service.yaml" \
  -d "group=DEFAULT_GROUP" \
  -d "content=$(cat microservices/nacos/configs/document-service.yaml)"

# 导入 gateway-service.yaml
curl -X POST "http://localhost:8848/nacos/v1/cs/configs" \
  -d "dataId=gateway-service.yaml" \
  -d "group=DEFAULT_GROUP" \
  -d "content=$(cat microservices/nacos/configs/gateway-service.yaml)"
```

## 验证配置

### 1. 在Nacos控制台验证
1. 登录Nacos控制台
2. 进入 "配置管理" → "配置列表"
3. 确认以下配置存在：
   - ✅ application-common.yaml
   - ✅ document-service.yaml
   - ✅ gateway-service.yaml

### 2. 通过API验证
```bash
# 查询 application-common.yaml
curl "http://localhost:8848/nacos/v1/cs/configs?dataId=application-common.yaml&group=DEFAULT_GROUP"

# 查询 document-service.yaml
curl "http://localhost:8848/nacos/v1/cs/configs?dataId=document-service.yaml&group=DEFAULT_GROUP"

# 查询 gateway-service.yaml
curl "http://localhost:8848/nacos/v1/cs/configs?dataId=gateway-service.yaml&group=DEFAULT_GROUP"
```

### 3. 启动服务验证
启动document-service，查看日志：
```
✅ Located property source: [
   BootstrapPropertySource {name='bootstrapProperties-document-service.yaml,DEFAULT_GROUP'}, 
   BootstrapPropertySource {name='bootstrapProperties-application-common.yaml,DEFAULT_GROUP'}
]
```

## 配置要点

### ⭐ 关键配置项

1. **文件上传大小**（必须配置）
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

2. **数据库连接**（必须配置）
```yaml
datasource:
  driver-class-name: com.mysql.cj.jdbc.Driver
  url: jdbc:mysql://localhost:3306/medical_ai?...
  username: root
  password: 123456
```

3. **文件存储路径**（新增）
```yaml
file:
  upload:
    base-path: uploads/documents
```

4. **AI API配置**（必须配置）
```yaml
ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-api-key
```

## 配置检查清单

上传配置前检查：
- [ ] MySQL数据库地址和密码正确
- [ ] 阿里云API Key有效
- [ ] 文件上传大小限制已设置（10MB）
- [ ] 文件存储路径已配置
- [ ] JWT密钥已设置
- [ ] 所有YAML格式正确（使用空格缩进，不用Tab）

上传配置后检查：
- [ ] Nacos控制台能看到所有配置
- [ ] 配置内容完整无误
- [ ] Group为DEFAULT_GROUP
- [ ] 配置格式为YAML

启动服务后检查：
- [ ] 服务能正常启动
- [ ] 日志显示配置加载成功
- [ ] 数据库连接成功
- [ ] 文件上传功能正常

## 常见问题

### Q1: 配置上传后服务还是报错？
**A:** 
1. 检查namespace是否正确（默认为public）
2. 检查Group是否为DEFAULT_GROUP
3. 重启服务
4. 查看服务启动日志

### Q2: 配置中的占位符没有被替换？
**A:**
1. 确认application-common.yaml已上传
2. 确认bootstrap.yml中shared-configs配置正确
3. 检查占位符格式：`${datasource.driver-class-name}`

### Q3: 文件上传还是限制1MB？
**A:**
1. 确认document-service.yaml和gateway-service.yaml都已配置
2. 确认配置已发布
3. 重启两个服务
4. 清除浏览器缓存

### Q4: 如何修改配置？
**A:**
1. 在Nacos控制台找到配置
2. 点击"编辑"
3. 修改内容
4. 点击"发布"
5. 服务会自动刷新（如果配置了@RefreshScope）

## 配置优先级

```
本地application.yml > Nacos服务配置 > Nacos共享配置(application-common.yaml) > 默认值
```

建议：
- 公共配置放在 `application-common.yaml`
- 服务特定配置放在 `{service-name}.yaml`
- 本地配置只用于开发测试

## 完成后

配置上传完成后：
1. 重启所有服务
2. 测试文件上传功能
3. 验证文件大小限制（10MB）
4. 测试文件下载和预览

## 快速命令

```bash
# 1. 检查Nacos是否运行
curl http://localhost:8848/nacos/

# 2. 查看所有配置
curl "http://localhost:8848/nacos/v1/cs/configs?search=accurate&dataId=&group=DEFAULT_GROUP&pageNo=1&pageSize=100"

# 3. 启动服务
cd microservices/document-service
mvn spring-boot:run

# 4. 测试上传
# 访问前端: http://localhost:5173
```

## 需要帮助？

参考文档：
- `NACOS_FILE_UPLOAD_CONFIG.md` - Nacos配置详细教程
- `NACOS_STARTUP_FIX.md` - Nacos启动问题修复
- `COMPLETE_SETUP_GUIDE.md` - 完整安装指南

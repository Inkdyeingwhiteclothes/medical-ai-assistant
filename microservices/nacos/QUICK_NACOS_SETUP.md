# Nacos快速配置指南（5分钟完成）

## 第一步：登录Nacos（1分钟）

```
访问: http://localhost:8848/nacos
用户名: nacos
密码: nacos
```

## 第二步：上传3个必需配置（3分钟）

### 配置1: application-common.yaml ⭐

1. 点击 "配置管理" → "配置列表" → "+" 
2. 填写：
   - **Data ID**: `application-common.yaml`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: `YAML`
3. 复制粘贴以下内容：

```yaml
spring:
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted

datasource:
  driver-class-name: com.mysql.cj.jdbc.Driver
  url: jdbc:mysql://localhost:3306/medical_ai?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
  username: root
  password: your-database-password

jwt:
  secret: your-jwt-secret-key-here-please-change-in-production
  expiration: 604800000
```

4. 点击 "发布"

### 配置2: document-service.yaml ⭐

1. 再次点击 "+"
2. 填写：
   - **Data ID**: `document-service.yaml`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: `YAML`
3. 复制粘贴以下内容：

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

ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here
    model: text-embedding-v4
    dimension: 1024
    fallback:
      enabled: true

rag:
  chunk:
    size: 500
    overlap: 50

file:
  upload:
    base-path: uploads/documents

logging:
  level:
    com.medical.document: DEBUG
```

4. 点击 "发布"

### 配置3: gateway-service.yaml ⭐

1. 再次点击 "+"
2. 填写：
   - **Data ID**: `gateway-service.yaml`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: `YAML`
3. 复制粘贴以下内容：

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
            - name: AuthFilter
        - id: document-service
          uri: lb://document-service
          predicates:
            - Path=/api/document/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
        - id: admin-user-service
          uri: lb://user-service
          predicates:
            - Path=/api/admin/user/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
        - id: usage-service
          uri: lb://chat-service
          predicates:
            - Path=/api/usage/**
          filters:
            - StripPrefix=1
            - name: AuthFilter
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

logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    com.medical.gateway: DEBUG
```

4. 点击 "发布"

## 第三步：验证配置（1分钟）

在配置列表中应该看到：
- ✅ application-common.yaml
- ✅ document-service.yaml
- ✅ gateway-service.yaml

## 第四步：启动服务

```bash
cd microservices/document-service
mvn spring-boot:run
```

查看日志，应该看到：
```
✅ Located property source: [
   BootstrapPropertySource {name='bootstrapProperties-document-service.yaml,DEFAULT_GROUP'}, 
   BootstrapPropertySource {name='bootstrapProperties-application-common.yaml,DEFAULT_GROUP'}
]
```

## 完成！

现在可以：
1. 上传最大10MB的PDF文件
2. 下载和预览文件
3. 管理文档

## 如果遇到问题

参考详细文档：
- `NACOS_CONFIG_CHECKLIST.md` - 完整配置清单
- `NACOS_FILE_UPLOAD_CONFIG.md` - 详细配置教程
- `NACOS_STARTUP_FIX.md` - 启动问题修复

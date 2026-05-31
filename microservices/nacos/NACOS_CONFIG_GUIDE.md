# Nacos 配置中心集成指南

## 📋 配置信息

### Nacos 服务器信息
- **命名空间 ID**: `17a13ffb-d917-4412-a95d-a99eb0ca921e`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: YAML

## 📦 需要在 Nacos 中创建的配置文件

### 配置文件列表

| Data ID | Group | 格式 | 说明 |
|---------|-------|------|------|
| gateway-service.yaml | DEFAULT_GROUP | YAML | 网关服务配置 |
| user-service.yaml | DEFAULT_GROUP | YAML | 用户服务配置 |
| chat-service.yaml | DEFAULT_GROUP | YAML | 聊天服务配置 |
| document-service.yaml | DEFAULT_GROUP | YAML | 文档服务配置 |
| application-common.yaml | DEFAULT_GROUP | YAML | 公共配置 |

## 🔧 配置步骤

### 1. 登录 Nacos 控制台

访问 Nacos 控制台（通常是 http://localhost:8848/nacos）

### 2. 选择命名空间

在控制台右上角选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`

### 3. 创建配置

点击"配置管理" -> "配置列表" -> "+" 按钮

### 4. 填写配置信息

对于每个配置文件：
- **Data ID**: 按照下面的配置文件名填写
- **Group**: DEFAULT_GROUP
- **配置格式**: YAML
- **配置内容**: 复制对应的 YAML 内容

## 📄 配置文件内容

### 1. application-common.yaml (公共配置)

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

# Eureka 公共配置
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 5
    lease-expiration-duration-in-seconds: 10

# JWT 公共配置
jwt:
  secret: your-jwt-secret-key-here-please-change-in-production
  expiration: 604800000
```

### 2. gateway-service.yaml (网关配置)

```yaml
server:
  port: 8080

spring:
  application:
    name: gateway-service
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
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

# JWT 配置（从公共配置继承）
jwt:
  secret: ${jwt.secret}
  expiration: ${jwt.expiration}

# Eureka 配置
eureka:
  client:
    service-url:
      defaultZone: ${eureka.client.service-url.defaultZone}
  instance:
    prefer-ip-address: ${eureka.instance.prefer-ip-address}

# 日志配置
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    com.medical.gateway: DEBUG
```

### 3. user-service.yaml (用户服务配置)

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  
  # 数据源配置
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
  
  # Jackson 配置
  jackson:
    date-format: ${spring.jackson.date-format}
    time-zone: ${spring.jackson.time-zone}

# MyBatis-Plus 配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: ${mybatis-plus.configuration.map-underscore-to-camel-case}
    log-impl: ${mybatis-plus.configuration.log-impl}
  global-config:
    db-config:
      id-type: ${mybatis-plus.global-config.db-config.id-type}
      logic-delete-field: ${mybatis-plus.global-config.db-config.logic-delete-field}

# JWT 配置
jwt:
  secret: ${jwt.secret}
  expiration: ${jwt.expiration}

# Eureka 配置
eureka:
  client:
    service-url:
      defaultZone: ${eureka.client.service-url.defaultZone}
  instance:
    prefer-ip-address: ${eureka.instance.prefer-ip-address}

# 日志配置
logging:
  level:
    com.medical.user: DEBUG
```

### 4. chat-service.yaml (聊天服务配置)

```yaml
server:
  port: 8082

spring:
  application:
    name: chat-service
  
  # 数据源配置
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
  
  # Jackson 配置
  jackson:
    date-format: ${spring.jackson.date-format}
    time-zone: ${spring.jackson.time-zone}

# MyBatis-Plus 配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: ${mybatis-plus.configuration.map-underscore-to-camel-case}
    log-impl: ${mybatis-plus.configuration.log-impl}
  global-config:
    db-config:
      id-type: ${mybatis-plus.global-config.db-config.id-type}
      logic-delete-field: ${mybatis-plus.global-config.db-config.logic-delete-field}

# AI API 配置
ai:
  thinking:
    enabled: true
  api:
    url: https://api.deepseek.com/v1/chat/completions
    key: your-deepseek-api-key-here
  embedding:
    api:
      url: https://api.openai.com/v1/embeddings
      key: your-openai-api-key-here
    model: text-embedding-ada-002
    fallback:
      enabled: true

# RAG 配置
rag:
  enabled: true
  retrieval:
    topk: 3
    fetch_k: 10
    min_score: 0.30
  chunk:
    size: 500
    overlap: 50

# 性能优化配置
performance:
  quick_response:
    enabled: true
  rag:
    skip_for_greeting: true

# 提示词工程配置
prompt:
  fewshot:
    enabled: true
  context:
    max_turns: 5
  system:
    base: "你是一名专业的医疗AI助手，请用通俗易懂的语言回答用户的医疗健康问题。"
    with_context: "你是一名专业的医疗AI助手，请基于提供的参考资料，用通俗易懂的语言回答用户的医疗健康问题。"
  medical_disclaimer: "注意：你提供的建议仅供参考，不能替代专业医疗诊断。如有严重症状或紧急情况，请及时就医或拨打急救电话。"

# Eureka 配置
eureka:
  client:
    service-url:
      defaultZone: ${eureka.client.service-url.defaultZone}
  instance:
    prefer-ip-address: ${eureka.instance.prefer-ip-address}

# 日志配置
logging:
  level:
    com.medical.chat: DEBUG
```

### 5. document-service.yaml (文档服务配置)

```yaml
server:
  port: 8083

spring:
  application:
    name: document-service
  
  # 数据源配置
  datasource:
    driver-class-name: ${datasource.driver-class-name}
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
  
  # Jackson 配置
  jackson:
    date-format: ${spring.jackson.date-format}
    time-zone: ${spring.jackson.time-zone}

# MyBatis-Plus 配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: ${mybatis-plus.configuration.map-underscore-to-camel-case}
    log-impl: ${mybatis-plus.configuration.log-impl}
  global-config:
    db-config:
      id-type: ${mybatis-plus.global-config.db-config.id-type}
      logic-delete-field: ${mybatis-plus.global-config.db-config.logic-delete-field}

# AI Embedding 配置
ai:
  embedding:
    api:
      url: https://api.openai.com/v1/embeddings
      key: your-openai-api-key-here
    model: text-embedding-ada-002
    fallback:
      enabled: true

# RAG 配置
rag:
  chunk:
    size: 500
    overlap: 50

# Eureka 配置
eureka:
  client:
    service-url:
      defaultZone: ${eureka.client.service-url.defaultZone}
  instance:
    prefer-ip-address: ${eureka.instance.prefer-ip-address}

# 日志配置
logging:
  level:
    com.medical.document: DEBUG
```

## 🔄 服务配置修改

### 1. 添加 Nacos 依赖

在各服务的 `pom.xml` 中添加：

```xml
<!-- Nacos Config -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>

<!-- Nacos Discovery -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

### 2. 创建 bootstrap.yml

在各服务的 `src/main/resources/` 目录下创建 `bootstrap.yml`：

**gateway-service/bootstrap.yml:**
```yaml
spring:
  application:
    name: gateway-service
  cloud:
    nacos:
      config:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
        group: DEFAULT_GROUP
        file-extension: yaml
        shared-configs:
          - data-id: application-common.yaml
            group: DEFAULT_GROUP
            refresh: true
      discovery:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
```

**user-service/bootstrap.yml:**
```yaml
spring:
  application:
    name: user-service
  cloud:
    nacos:
      config:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
        group: DEFAULT_GROUP
        file-extension: yaml
        shared-configs:
          - data-id: application-common.yaml
            group: DEFAULT_GROUP
            refresh: true
      discovery:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
```

**chat-service/bootstrap.yml:**
```yaml
spring:
  application:
    name: chat-service
  cloud:
    nacos:
      config:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
        group: DEFAULT_GROUP
        file-extension: yaml
        shared-configs:
          - data-id: application-common.yaml
            group: DEFAULT_GROUP
            refresh: true
      discovery:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
```

**document-service/bootstrap.yml:**
```yaml
spring:
  application:
    name: document-service
  cloud:
    nacos:
      config:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
        group: DEFAULT_GROUP
        file-extension: yaml
        shared-configs:
          - data-id: application-common.yaml
            group: DEFAULT_GROUP
            refresh: true
      discovery:
        server-addr: localhost:8848
        namespace: 17a13ffb-d917-4412-a95d-a99eb0ca921e
```

## 📥 Nacos 配置导入方式

### 方式一：手动创建（推荐）

1. 登录 Nacos 控制台
2. 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
3. 点击"配置管理" -> "配置列表" -> "+"
4. 依次创建上述 5 个配置文件

### 方式二：使用 Nacos Open API

```bash
# 创建 application-common.yaml
curl -X POST 'http://localhost:8848/nacos/v1/cs/configs' \
  -d 'dataId=application-common.yaml' \
  -d 'group=DEFAULT_GROUP' \
  -d 'tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e' \
  -d 'content=<配置内容>' \
  -d 'type=yaml'

# 其他配置文件类似...
```

### 方式三：使用配置文件导入

Nacos 支持批量导入配置，可以使用 ZIP 包导入。

## ✅ 验证配置

### 1. 检查配置是否创建成功

在 Nacos 控制台查看配置列表，应该看到 5 个配置文件。

### 2. 启动服务验证

启动服务后，查看日志，应该看到：
```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-application-common.yaml'}]
Located property source: [BootstrapPropertySource {name='bootstrapProperties-gateway-service.yaml'}]
```

### 3. 测试配置热更新

修改 Nacos 中的配置，服务应该自动刷新（需要在类上添加 `@RefreshScope` 注解）。

## 🔧 配置优先级

1. Nacos 配置中心（最高优先级）
2. bootstrap.yml
3. application.yml（最低优先级）

## 📝 注意事项

1. **命名空间 ID**: 确保使用正确的命名空间 ID
2. **Group**: 统一使用 `DEFAULT_GROUP`
3. **配置格式**: 必须选择 YAML 格式
4. **敏感信息**: 生产环境需要修改数据库密码、JWT secret、API Key
5. **配置刷新**: 需要在 Bean 上添加 `@RefreshScope` 注解才能动态刷新

## 🚀 快速开始

1. 确保 Nacos 服务器已启动
2. 在 Nacos 中创建上述 5 个配置文件
3. 修改各服务的 pom.xml 添加 Nacos 依赖
4. 创建各服务的 bootstrap.yml
5. 启动服务验证

## 📞 问题排查

### 配置无法加载
- 检查命名空间 ID 是否正确
- 检查 Nacos 服务器地址是否正确
- 检查配置文件名称是否正确

### 服务无法注册
- 检查 Nacos Discovery 配置
- 检查网络连接
- 查看服务日志

---

**配置完成后，你的微服务将使用 Nacos 作为配置中心和服务注册中心！** 🎉

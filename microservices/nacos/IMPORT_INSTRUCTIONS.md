# Nacos 配置导入说明

## 📦 配置文件位置

所有配置文件位于 `microservices/nacos/configs/` 目录：

```
nacos/
├── configs/
│   ├── application-common.yaml      # 公共配置
│   ├── gateway-service.yaml         # 网关配置
│   ├── user-service.yaml            # 用户服务配置
│   ├── chat-service.yaml            # 聊天服务配置
│   └── document-service.yaml        # 文档服务配置
├── NACOS_CONFIG_GUIDE.md            # 详细配置指南
└── IMPORT_INSTRUCTIONS.md           # 本文档
```

## 🚀 快速导入步骤

### 方式一：手动导入（推荐）

#### 1. 登录 Nacos 控制台
访问：http://localhost:8848/nacos
- 默认用户名：nacos
- 默认密码：nacos

#### 2. 选择命名空间
在右上角选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`

#### 3. 创建配置
点击"配置管理" -> "配置列表" -> "+" 按钮

#### 4. 依次创建以下配置

##### 配置 1: application-common.yaml
- **Data ID**: `application-common.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 复制 `configs/application-common.yaml` 的内容

##### 配置 2: gateway-service.yaml
- **Data ID**: `gateway-service.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 复制 `configs/gateway-service.yaml` 的内容

##### 配置 3: user-service.yaml
- **Data ID**: `user-service.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 复制 `configs/user-service.yaml` 的内容

##### 配置 4: chat-service.yaml
- **Data ID**: `chat-service.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 复制 `configs/chat-service.yaml` 的内容

##### 配置 5: document-service.yaml
- **Data ID**: `document-service.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 复制 `configs/document-service.yaml` 的内容

### 方式二：使用 Nacos Open API

创建一个脚本文件 `import-nacos-config.sh`：

```bash
#!/bin/bash

NACOS_SERVER="http://localhost:8848"
NAMESPACE="17a13ffb-d917-4412-a95d-a99eb0ca921e"
GROUP="DEFAULT_GROUP"

# 导入 application-common.yaml
curl -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
  -d "dataId=application-common.yaml" \
  -d "group=${GROUP}" \
  -d "tenant=${NAMESPACE}" \
  -d "type=yaml" \
  --data-urlencode "content=$(cat configs/application-common.yaml)"

# 导入 gateway-service.yaml
curl -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
  -d "dataId=gateway-service.yaml" \
  -d "group=${GROUP}" \
  -d "tenant=${NAMESPACE}" \
  -d "type=yaml" \
  --data-urlencode "content=$(cat configs/gateway-service.yaml)"

# 导入 user-service.yaml
curl -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
  -d "dataId=user-service.yaml" \
  -d "group=${GROUP}" \
  -d "tenant=${NAMESPACE}" \
  -d "type=yaml" \
  --data-urlencode "content=$(cat configs/user-service.yaml)"

# 导入 chat-service.yaml
curl -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
  -d "dataId=chat-service.yaml" \
  -d "group=${GROUP}" \
  -d "tenant=${NAMESPACE}" \
  -d "type=yaml" \
  --data-urlencode "content=$(cat configs/chat-service.yaml)"

# 导入 document-service.yaml
curl -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
  -d "dataId=document-service.yaml" \
  -d "group=${GROUP}" \
  -d "tenant=${NAMESPACE}" \
  -d "type=yaml" \
  --data-urlencode "content=$(cat configs/document-service.yaml)"

echo "配置导入完成！"
```

运行脚本：
```bash
chmod +x import-nacos-config.sh
./import-nacos-config.sh
```

### 方式三：使用 Nacos 配置导出/导入功能

1. 在 Nacos 控制台，点击"配置管理" -> "配置列表"
2. 点击"导入配置"按钮
3. 选择 ZIP 文件（需要先将配置文件打包成 ZIP）

## ✅ 验证配置

### 1. 检查配置列表
在 Nacos 控制台的配置列表中，应该看到 5 个配置文件：
- application-common.yaml
- gateway-service.yaml
- user-service.yaml
- chat-service.yaml
- document-service.yaml

### 2. 查看配置内容
点击每个配置的"详情"按钮，确认内容正确。

### 3. 测试配置加载
启动任意一个服务，查看日志，应该看到：
```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-application-common.yaml'}]
Located property source: [BootstrapPropertySource {name='bootstrapProperties-xxx-service.yaml'}]
```

## 🔧 配置修改建议

### 生产环境必须修改的配置

在 `application-common.yaml` 中：

1. **数据库密码**
```yaml
datasource:
  password: YOUR_PRODUCTION_PASSWORD  # 修改为生产环境密码
```

2. **JWT 密钥**
```yaml
jwt:
  secret: YOUR_STRONG_SECRET_KEY  # 至少 32 位随机字符串
```

在 `chat-service.yaml` 中：

3. **AI API Key**
```yaml
ai:
  api:
    key: YOUR_DEEPSEEK_API_KEY  # 修改为你的 API Key
  embedding:
    api:
      key: YOUR_OPENAI_API_KEY  # 修改为你的 OpenAI API Key
```

在 `document-service.yaml` 中：

4. **Embedding API Key**
```yaml
ai:
  embedding:
    api:
      key: YOUR_OPENAI_API_KEY  # 修改为你的 OpenAI API Key
```

## 📝 配置说明

### 配置优先级
1. Nacos 配置中心（最高）
2. bootstrap.yml
3. application.yml（最低）

### 配置刷新
- 修改 Nacos 中的配置后，服务会自动刷新
- 需要在 Bean 上添加 `@RefreshScope` 注解

### 共享配置
- `application-common.yaml` 是所有服务的共享配置
- 各服务可以通过 `${key}` 引用共享配置的值

## 🐛 常见问题

### 1. 配置无法加载
**原因**：命名空间 ID 不正确
**解决**：确认使用 `17a13ffb-d917-4412-a95d-a99eb0ca921e`

### 2. 服务启动失败
**原因**：Nacos 服务器未启动或地址不正确
**解决**：检查 bootstrap.yml 中的 `server-addr`

### 3. 配置不生效
**原因**：配置格式错误或 Data ID 不匹配
**解决**：检查配置格式和文件名

### 4. 无法连接 Nacos
**原因**：网络问题或 Nacos 服务未启动
**解决**：
```bash
# 检查 Nacos 是否启动
curl http://localhost:8848/nacos/

# 启动 Nacos
sh startup.sh -m standalone
```

## 📞 获取帮助

如有问题，请：
1. 查看 [NACOS_CONFIG_GUIDE.md](NACOS_CONFIG_GUIDE.md)
2. 查看 Nacos 官方文档
3. 检查服务日志

---

**配置导入完成后，你的微服务将使用 Nacos 作为配置中心！** 🎉

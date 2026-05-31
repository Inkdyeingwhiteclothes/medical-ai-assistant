# 阿里云 DashScope API 配置说明

## 📋 你的 API Key

```
your-dashscope-api-key-here
```

⚠️ **重要提示**：这是你的私密 API Key，请妥善保管，不要泄露给他人。

---

## 🚀 快速配置步骤

### 第零步：确保 Nacos 已启动并可访问

#### 1. 检查 Nacos 是否启动

**Windows:**
```bash
tasklist | findstr "java"
netstat -ano | findstr "8848"
```

**Linux/Mac:**
```bash
ps -ef | grep nacos
lsof -i :8848
```

#### 2. 如果 Nacos 未启动，启动 Nacos

**Windows:**
```bash
cd nacos\bin
startup.cmd -m standalone
```

**Linux/Mac:**
```bash
cd nacos/bin
sh startup.sh -m standalone
```

#### 3. 测试 Nacos 连接

```bash
# 测试健康检查
curl http://localhost:8848/nacos/v1/console/health/readiness

# 预期响应：ok
```

#### 4. 访问 Nacos 控制台

访问：http://localhost:8848/nacos

- 用户名：`nacos`
- 密码：`nacos`

如果能正常访问登录页面，说明 Nacos 已启动成功。

#### 5. 检查命名空间是否存在

登录后，点击"命名空间"，查看是否存在命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`

**如果不存在，创建命名空间：**
- 点击"新建命名空间"
- 命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
- 命名空间名：`microservices`
- 点击"确定"

---

### 第一步：导入配置到 Nacos

如果还没有导入配置文件，请先导入：

**Windows:**
```bash
cd microservices\nacos
import-nacos-config.bat
```

**Linux/Mac:**
```bash
cd microservices/nacos
chmod +x import-nacos-config.sh
./import-nacos-config.sh
```

或者手动导入（推荐）：
1. 访问 Nacos 控制台：http://localhost:8848/nacos
2. 登录（默认 nacos/nacos）
3. 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
4. 依次创建 5 个配置文件（从 `nacos/configs/` 目录复制内容）

---

### 第二步：配置 API Keys

#### 1. 配置 chat-service.yaml

登录 Nacos 控制台，找到 `chat-service.yaml`，修改以下内容：

```yaml
# AI API 配置
ai:
  thinking:
    enabled: true
  api:
    url: https://api.deepseek.com/v1/chat/completions
    key: your-deepseek-api-key-here  # DeepSeek API Key（需要替换为你的）
  embedding:
    api:
      # 阿里云 DashScope Embedding API（OpenAI 兼容接口）
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here  # ← 你的阿里云 API Key
    # 推荐使用 text-embedding-v4（性能最强）
    model: text-embedding-v4
    # 向量维度（可选：2048, 1536, 1024, 768, 512, 256, 128, 64）
    dimension: 1024
    fallback:
      enabled: false  # 已配置 API Key，可以设为 false
```

#### 2. 配置 document-service.yaml

找到 `document-service.yaml`，修改以下内容：

```yaml
# AI Embedding 配置
ai:
  embedding:
    api:
      # 阿里云 DashScope Embedding API（OpenAI 兼容接口）
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here  # ← 你的阿里云 API Key
    # 推荐使用 text-embedding-v4（性能最强）
    model: text-embedding-v4
    # 向量维度（可选：2048, 1536, 1024, 768, 512, 256, 128, 64）
    dimension: 1024
    fallback:
      enabled: false  # 已配置 API Key，可以设为 false
```

#### 3. 配置 application-common.yaml

找到 `application-common.yaml`，修改以下内容：

```yaml
# 数据源配置
datasource:
  driver-class-name: com.mysql.cj.jdbc.Driver
  url: jdbc:mysql://localhost:3306/medical_ai?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
  username: root
  password: YOUR_DATABASE_PASSWORD  # ← 修改为你的数据库密码

# JWT 配置
jwt:
  secret: YOUR_JWT_SECRET_KEY_AT_LEAST_32_CHARACTERS_LONG  # ← 修改为强密钥（至少32位）
  expiration: 86400000
```

---

### 第三步：测试 API Key

在配置之前，先测试一下你的 API Key 是否有效：

```bash
curl -X POST https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-dashscope-api-key-here" \
  -d '{
    "model": "text-embedding-v4",
    "input": "测试文本",
    "dimensions": 1024
  }'
```

**预期响应**：
```json
{
  "object": "list",
  "data": [
    {
      "object": "embedding",
      "embedding": [0.123, -0.456, ...],
      "index": 0
    }
  ],
  "model": "text-embedding-v4",
  "usage": {
    "prompt_tokens": 2,
    "total_tokens": 2
  }
}
```

如果返回错误，请检查：
1. API Key 是否正确
2. 网络连接是否正常
3. 阿里云账号是否已开通百炼服务

---

## 📝 配置检查清单

### Nacos 连接检查
- [ ] Nacos 已启动（端口 8848）
- [ ] 可以访问 Nacos 控制台（http://localhost:8848/nacos）
- [ ] 命名空间 `17a13ffb-d917-4412-a95d-a99eb0ca921e` 已创建
- [ ] 可以正常登录 Nacos 控制台

### 必需配置
- [ ] 已导入 5 个配置文件到 Nacos
- [ ] 已在 `chat-service.yaml` 中配置阿里云 API Key
- [ ] 已在 `document-service.yaml` 中配置阿里云 API Key
- [ ] 已在 `application-common.yaml` 中配置数据库密码
- [ ] 已在 `application-common.yaml` 中配置 JWT 密钥
- [ ] 已测试 API Key 有效性

### DeepSeek API Key（可选）
- [ ] 如果需要使用 DeepSeek 对话功能，需要替换 `chat-service.yaml` 中的 DeepSeek API Key

---

## 🎯 配置完成后的启动顺序

1. **启动 Nacos**（如果还没启动）
   ```bash
   # Windows
   cd nacos\bin
   startup.cmd -m standalone

   # Linux/Mac
   cd nacos/bin
   sh startup.sh -m standalone
   ```

2. **启动 Eureka Server**
   ```bash
   cd microservices/eureka-server
   mvn spring-boot:run
   ```

3. **启动 Gateway Service**
   ```bash
   cd microservices/gateway-service
   mvn spring-boot:run
   ```

4. **启动 User Service**
   ```bash
   cd microservices/user-service
   mvn spring-boot:run
   ```

5. **启动 Chat Service**
   ```bash
   cd microservices/chat-service
   mvn spring-boot:run
   ```

6. **启动 Document Service**
   ```bash
   cd microservices/document-service
   mvn spring-boot:run
   ```

---

## ✅ 验证配置

启动服务后，查看日志中是否有以下信息：

```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-application-common.yaml'}]
Located property source: [BootstrapPropertySource {name='bootstrapProperties-chat-service.yaml'}]
```

如果看到这些日志，说明配置已成功加载。

---

## 💡 关于阿里云 DashScope API

### 优势
- ✅ 国内访问稳定，无需翻墙
- ✅ 成本低（每千 Token 仅 0.0005 元）
- ✅ 性能强（text-embedding-v4 在 MTEB 评测中表现优异）
- ✅ 支持 100+ 语种
- ✅ 提供 100 万 Token 免费额度（90 天有效期）

### 模型选择
- **text-embedding-v4**（推荐）：性能最强，支持 100+ 语种
- **维度选择**：
  - 1024（推荐）：性能与成本平衡
  - 2048：追求高精度
  - 512：资源受限场景

### 费用说明
- 每千 Token：0.0005 元
- 免费额度：100 万 Token（开通后 90 天内有效）
- 一般使用场景下，免费额度足够使用很长时间

---

## ❓ 常见问题

### Q1: 无法访问 Nacos 控制台怎么办？
**A**: 
1. 检查 Nacos 是否已启动（查看进程和端口）
2. 查看 Nacos 启动日志：`nacos/logs/start.out`
3. 重启 Nacos 服务
4. 检查防火墙是否阻止端口 8848
5. 参考 [NACOS_CONNECTION_TEST.md](NACOS_CONNECTION_TEST.md) 进行详细排查

### Q2: 命名空间不存在怎么办？
**A**: 
1. 登录 Nacos 控制台
2. 点击"命名空间"
3. 点击"新建命名空间"
4. 命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
5. 命名空间名：`microservices`
6. 点击"确定"

### Q3: 服务无法连接 Nacos 怎么办？
**A**: 
1. 确认 Nacos 已启动
2. 测试网络连接：`curl http://localhost:8848/nacos/v1/console/health/readiness`
3. 检查 bootstrap.yml 中的 server-addr 配置
4. 查看服务启动日志中的错误信息
5. 参考 [NACOS_CONNECTION_TEST.md](NACOS_CONNECTION_TEST.md) 进行详细排查

### Q4: API Key 无效怎么办？
**A**: 
1. 检查 API Key 是否完整复制
2. 确认阿里云账号已开通百炼服务
3. 访问 https://bailian.console.aliyun.com/ 查看 API Key 状态

### Q5: 服务启动失败怎么办？
**A**: 
1. 检查 Nacos 是否已启动
2. 检查配置文件是否已正确导入
3. 查看服务日志中的错误信息
4. 确认数据库连接是否正常

### Q6: 文档上传失败怎么办？
**A**: 
1. 检查 API Key 是否配置正确
2. 查看服务日志中的错误信息
3. 确认网络连接是否正常
4. 测试 API Key 是否有效（使用上面的测试命令）

---

## 📞 获取帮助

如果遇到问题，可以：
1. 查看 [NACOS_CONNECTION_TEST.md](NACOS_CONNECTION_TEST.md) - Nacos 连接测试和故障排查
2. 查看服务日志中的详细错误信息
3. 检查 Nacos 配置是否正确
4. 参考 [API_KEYS_CONFIGURATION.md](API_KEYS_CONFIGURATION.md) 获取更多信息
5. 访问阿里云文档：https://help.aliyun.com/zh/model-studio/

---

**祝你配置顺利！** 🎉

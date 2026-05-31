# 🔑 API Keys 配置指南

## 📋 需要配置的 API Keys

你需要配置以下 API Keys：

### 1. DeepSeek API Key（必需）
**用途**: AI 对话功能
**服务**: Chat Service
**配置文件**: `chat-service.yaml`

### 2. 阿里云 DashScope API Key（推荐，用于 Embedding）
**用途**: 文档向量化（RAG 功能）
**服务**: Chat Service + Document Service
**配置文件**: `chat-service.yaml` 和 `document-service.yaml`
**优势**: 
- 国内访问稳定，无需翻墙
- 成本更低（每千 Token 仅 0.0005 元）
- 支持 100+ 语种
- 提供 100 万 Token 免费额度

---

## 🔧 详细配置说明

### 配置 1: DeepSeek API Key（必需）

#### 获取方式
1. 访问 DeepSeek 官网：https://platform.deepseek.com/
2. 注册/登录账号
3. 进入 API Keys 页面
4. 创建新的 API Key
5. 复制 API Key（格式：`sk-xxxxxxxxxxxxxxxx`）

#### 配置位置
**Nacos 配置文件**: `chat-service.yaml`

**配置路径**:
```yaml
ai:
  api:
    url: https://api.deepseek.com/v1/chat/completions
    key: your-deepseek-api-key-here  # ← 修改这里
```

#### 修改步骤
1. 登录 Nacos 控制台：http://localhost:8848/nacos
2. 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
3. 找到配置：`chat-service.yaml`
4. 点击"编辑"
5. 找到 `ai.api.key` 配置项
6. 替换为你的 DeepSeek API Key
7. 点击"发布"

#### 示例
```yaml
ai:
  api:
    url: https://api.deepseek.com/v1/chat/completions
    key: sk-1234567890abcdef1234567890abcdef  # 你的真实 API Key
```

---

### 配置 2: 阿里云 DashScope API Key（推荐）

#### 用途说明
阿里云 DashScope API Key 用于以下功能：
- **文档向量化**：将文档转换为向量用于 RAG 检索
- **语义搜索**：提高文档检索的准确性

✨ **推荐理由**：
- 国内访问稳定，无需翻墙
- 成本更低（每千 Token 仅 0.0005 元，OpenAI 为 0.0001 美元约 0.0007 元）
- 性能更强（text-embedding-v4 在 MTEB 评测中表现优异）
- 支持 100+ 语种（包括中文、英语、日语、韩语等）
- 提供 100 万 Token 免费额度（有效期 90 天）

⚠️ **注意**：
- 如果不配置，RAG 功能将使用降级模式（fallback）
- 聊天功能不受影响，仍然可以正常使用
- 只有需要上传文档和使用 RAG 检索时才需要

#### 获取方式
1. 访问阿里云百炼平台：https://bailian.console.aliyun.com/
2. 注册/登录阿里云账号
3. 进入 API Key 管理页面：https://bailian.console.aliyun.com/#/api-key
4. 点击"创建 API Key"
5. 复制 API Key（格式：`sk-xxxxxxxxxxxxxxxx`）

📖 **详细文档**：https://help.aliyun.com/zh/model-studio/get-api-key

#### 配置位置 1: Chat Service
**Nacos 配置文件**: `chat-service.yaml`

**配置路径**:
```yaml
ai:
  embedding:
    api:
      # 阿里云 DashScope Embedding API（OpenAI 兼容接口）
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here  # ← 修改这里
    # 推荐使用 text-embedding-v4（性能最强）
    model: text-embedding-v4
    # 向量维度（可选：2048, 1536, 1024, 768, 512, 256, 128, 64）
    dimension: 1024
    fallback:
      enabled: true  # 如果不配置 API Key，保持为 true
```

#### 配置位置 2: Document Service
**Nacos 配置文件**: `document-service.yaml`

**配置路径**:
```yaml
ai:
  embedding:
    api:
      # 阿里云 DashScope Embedding API（OpenAI 兼容接口）
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: your-dashscope-api-key-here  # ← 修改这里
    # 推荐使用 text-embedding-v4（性能最强）
    model: text-embedding-v4
    # 向量维度（可选：2048, 1536, 1024, 768, 512, 256, 128, 64）
    dimension: 1024
    fallback:
      enabled: true  # 如果不配置 API Key，保持为 true
```

#### 修改步骤
1. 登录 Nacos 控制台：http://localhost:8848/nacos
2. 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
3. 找到配置：`chat-service.yaml`
4. 点击"编辑"
5. 找到 `ai.embedding.api.key` 配置项
6. 替换为你的 DashScope API Key
7. 点击"发布"
8. 重复步骤 3-7，修改 `document-service.yaml`

#### 示例
```yaml
ai:
  embedding:
    api:
      url: https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings
      key: sk-1234567890abcdef1234567890abcdef  # 你的真实 DashScope API Key
    model: text-embedding-v4
    dimension: 1024
    fallback:
      enabled: false  # 配置了 API Key 后可以设为 false
```

#### 模型选择建议

| 模型 | 向量维度 | 适用场景 | 性能 | 成本 |
|------|---------|---------|------|------|
| text-embedding-v4 | 1024（推荐） | 通用场景，性能与成本平衡 | ⭐⭐⭐⭐⭐ | 0.0005元/千Token |
| text-embedding-v4 | 2048 | 高精度要求场景 | ⭐⭐⭐⭐⭐ | 0.0005元/千Token |
| text-embedding-v4 | 512 | 资源受限场景 | ⭐⭐⭐⭐ | 0.0005元/千Token |
| text-embedding-v3 | 1024 | 预算敏感场景 | ⭐⭐⭐⭐ | 0.0005元/千Token |

---

## 📊 配置优先级

### 必需配置（影响核心功能）
1. ✅ **DeepSeek API Key** - 必须配置，否则聊天功能无法使用

### 推荐配置（增强功能）
2. ⭐ **阿里云 DashScope API Key** - 推荐配置，用于 RAG 文档向量化
   - 不配置：聊天功能正常，但文档上传和 RAG 检索功能受限
   - 配置后：完整的 RAG 功能可用
   - 优势：国内访问稳定、成本低、性能强、有免费额度

---

## 🔒 安全建议

### 1. API Key 安全
- ❌ 不要将 API Key 提交到 Git
- ❌ 不要在公开场合分享 API Key
- ✅ 定期轮换 API Key
- ✅ 使用环境变量或配置中心（Nacos）管理

### 2. 权限控制
- 在 API 提供商平台设置使用限额
- 监控 API 使用情况
- 及时发现异常调用

### 3. 成本控制
- DeepSeek：按 token 计费，注意控制使用量
- OpenAI：按 token 计费，建议设置月度预算

---

## 🧪 测试 API Key

### 测试 DeepSeek API Key

```bash
curl -X POST https://api.deepseek.com/v1/chat/completions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_DEEPSEEK_API_KEY" \
  -d '{
    "model": "deepseek-chat",
    "messages": [{"role": "user", "content": "Hello"}],
    "max_tokens": 10
  }'
```

**预期响应**：
```json
{
  "choices": [
    {
      "message": {
        "role": "assistant",
        "content": "Hello! How can I..."
      }
    }
  ]
}
```

### 测试阿里云 DashScope API Key

```bash
curl -X POST https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_DASHSCOPE_API_KEY" \
  -d '{
    "model": "text-embedding-v4",
    "input": "Hello world",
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

---

## 📝 配置检查清单

### DeepSeek API Key
- [ ] 已注册 DeepSeek 账号
- [ ] 已创建 API Key
- [ ] 已在 Nacos 中配置到 `chat-service.yaml`
- [ ] 已测试 API Key 有效性
- [ ] 服务启动后聊天功能正常

### 阿里云 DashScope API Key（推荐）
- [ ] 已注册阿里云账号
- [ ] 已开通百炼服务
- [ ] 已创建 API Key
- [ ] 已在 Nacos 中配置到 `chat-service.yaml`
- [ ] 已在 Nacos 中配置到 `document-service.yaml`
- [ ] 已测试 API Key 有效性
- [ ] 文档上传功能正常

---

## 🚀 快速配置步骤

### 最小配置（只配置必需项）

1. **获取 DeepSeek API Key**
   - 访问：https://platform.deepseek.com/
   - 创建 API Key

2. **配置到 Nacos**
   - 登录 Nacos 控制台
   - 编辑 `chat-service.yaml`
   - 修改 `ai.api.key`
   - 发布配置

3. **启动服务测试**
   - 启动 Chat Service
   - 测试聊天功能

### 完整配置（包含推荐项）

1. **获取 DeepSeek API Key**（同上）

2. **获取阿里云 DashScope API Key**
   - 访问：https://bailian.console.aliyun.com/
   - 开通百炼服务
   - 创建 API Key

3. **配置到 Nacos**
   - 编辑 `chat-service.yaml`
     - 修改 `ai.api.key`（DeepSeek）
     - 修改 `ai.embedding.api.key`（DashScope）
   - 编辑 `document-service.yaml`
     - 修改 `ai.embedding.api.key`（DashScope）
   - 发布配置

4. **启动服务测试**
   - 启动所有服务
   - 测试聊天功能
   - 测试文档上传功能

---

## 🔄 配置更新

### 如何更新 API Key

1. 登录 Nacos 控制台
2. 找到对应的配置文件
3. 点击"编辑"
4. 修改 API Key
5. 点击"发布"
6. 服务会自动刷新配置（无需重启）

### 配置生效时间

- Nacos 配置更新后，服务会在 **几秒内** 自动刷新
- 无需重启服务
- 下一次 API 调用将使用新的 API Key

---

## ❓ 常见问题

### Q1: 我没有阿里云 DashScope API Key，能用吗？
**A**: 可以！DashScope API Key 是推荐配置。
- 聊天功能完全不受影响
- 只有文档向量化功能会受限
- 系统会使用降级模式（fallback）

### Q2: 为什么推荐使用阿里云而不是 OpenAI？
**A**: 阿里云有以下优势：
- 国内访问稳定，无需翻墙
- 成本更低（约为 OpenAI 的 70%）
- 性能更强（text-embedding-v4 在多项评测中领先）
- 支持更多语种（100+ vs OpenAI 的有限支持）
- 提供 100 万 Token 免费额度

### Q3: DeepSeek API Key 收费吗？
**A**: 是的，DeepSeek 按 token 使用量计费。
- 新用户通常有免费额度
- 具体价格查看：https://platform.deepseek.com/pricing

### Q4: 阿里云 DashScope 收费吗？
**A**: 是的，但成本很低。
- text-embedding-v4：每千 tokens 仅 0.0005 元
- 新用户有 100 万 Token 免费额度（90 天有效期）
- 具体价格查看：https://help.aliyun.com/zh/model-studio/billing-for-model-studio

### Q5: 可以使用其他 Embedding 服务吗？
**A**: 可以！只要兼容 OpenAI API 格式即可。
- 修改配置文件中的 `url` 和 `key`
- 确保 API 接口格式兼容
- 例如：可以使用其他国内的 Embedding 服务

### Q6: API Key 配置错误会怎样？
**A**: 
- DeepSeek API Key 错误：聊天功能无法使用，返回错误信息
- DashScope API Key 错误：文档上传失败，但聊天功能正常

### Q7: 向量维度应该选择多少？
**A**: 推荐使用 1024 维度（默认值）
- 1024：性能与成本的最佳平衡，适用于绝大多数场景
- 2048：追求高精度，但存储和计算成本增加
- 512：资源受限场景，但会损失部分语义信息

---

## 📞 获取帮助

如果遇到 API Key 配置问题：

1. 检查 API Key 格式是否正确
2. 测试 API Key 是否有效（使用上面的测试命令）
3. 查看服务日志中的错误信息
4. 确认 Nacos 配置已正确发布

---

## 🎯 总结

### 必须配置
- ✅ **DeepSeek API Key** - 用于 AI 对话

### 推荐配置
- ⭐ **阿里云 DashScope API Key** - 用于文档向量化（如果需要 RAG 功能）
  - 国内访问稳定
  - 成本更低
  - 性能更强
  - 有免费额度

### 配置位置
- **chat-service.yaml** - DeepSeek + DashScope
- **document-service.yaml** - DashScope

### 配置方式
- 在 Nacos 控制台编辑配置文件
- 修改后点击"发布"
- 服务自动刷新，无需重启

---

**配置完成后，你的 AI 助手就可以正常工作了！** 🎉

# Nacos 配置中心集成

## 📁 目录结构

```
nacos/
├── configs/                          # 配置文件目录
│   ├── application-common.yaml       # 公共配置
│   ├── gateway-service.yaml          # 网关配置
│   ├── user-service.yaml             # 用户服务配置
│   ├── chat-service.yaml             # 聊天服务配置
│   └── document-service.yaml         # 文档服务配置
├── NACOS_CONFIG_GUIDE.md             # 详细配置指南
├── IMPORT_INSTRUCTIONS.md            # 导入说明
├── import-nacos-config.sh            # Linux/Mac 导入脚本
├── import-nacos-config.bat           # Windows 导入脚本
└── README.md                         # 本文档
```

## 🚀 快速开始

### 方式一：手动导入（推荐）

1. 登录 Nacos 控制台：http://localhost:8848/nacos
2. 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
3. 依次创建 5 个配置文件（从 `configs/` 目录复制内容）

详细步骤请查看：[IMPORT_INSTRUCTIONS.md](IMPORT_INSTRUCTIONS.md)

### 方式二：使用脚本导入

**Linux/Mac:**
```bash
cd microservices/nacos
chmod +x import-nacos-config.sh
./import-nacos-config.sh
```

**Windows:**
```cmd
cd microservices\nacos
import-nacos-config.bat
```

## 📋 配置文件说明

| 文件名 | 说明 | 优先级 |
|--------|------|--------|
| application-common.yaml | 所有服务的公共配置 | 低 |
| gateway-service.yaml | 网关服务专属配置 | 高 |
| user-service.yaml | 用户服务专属配置 | 高 |
| chat-service.yaml | 聊天服务专属配置 | 高 |
| document-service.yaml | 文档服务专属配置 | 高 |

## 🔧 Nacos 配置信息

- **命名空间 ID**: `17a13ffb-d917-4412-a95d-a99eb0ca921e`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`

## 📚 详细文档

- **[NACOS_CONFIG_GUIDE.md](NACOS_CONFIG_GUIDE.md)** - 完整的配置指南
- **[IMPORT_INSTRUCTIONS.md](IMPORT_INSTRUCTIONS.md)** - 导入说明

## ✅ 验证配置

导入后，在 Nacos 控制台应该看到 5 个配置文件：

- ✅ application-common.yaml
- ✅ gateway-service.yaml
- ✅ user-service.yaml
- ✅ chat-service.yaml
- ✅ document-service.yaml

## 🔐 安全提示

生产环境请务必修改以下配置：

1. **数据库密码** (application-common.yaml)
2. **JWT 密钥** (application-common.yaml)
3. **DeepSeek API Key** (chat-service.yaml)
4. **OpenAI API Key** (chat-service.yaml, document-service.yaml)

## 📞 获取帮助

如有问题，请查看：
1. [NACOS_CONFIG_GUIDE.md](NACOS_CONFIG_GUIDE.md) - 详细指南
2. [IMPORT_INSTRUCTIONS.md](IMPORT_INSTRUCTIONS.md) - 导入说明
3. Nacos 官方文档

---

**配置完成后，你的微服务将使用 Nacos 作为配置中心！** 🎉

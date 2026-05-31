# 🏥 医疗问答 AI 助手

<div align="center">

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5.26-4FC08D.svg)](https://vuejs.org/)
[![Java](https://img.shields.io/badge/Java-1.8-orange.svg)](https://www.oracle.com/java/)
[![Node](https://img.shields.io/badge/Node-%3E%3D20.19.0-green.svg)](https://nodejs.org/)

基于 Spring Cloud 微服务架构和 Vue 3 的智能医疗问答系统

[功能特性](#-功能特性) • [技术栈](#-技术栈) • [快速开始](#-快速开始) • [项目结构](#-项目结构) • [配置说明](#-配置说明) • [部署指南](#-部署指南)

</div>

---

## 📖 项目简介

医疗问答 AI 助手是一个基于大语言模型（LLM）的智能医疗咨询系统，采用微服务架构设计，支持多轮对话、文档检索增强生成（RAG）、用户管理等功能。系统集成了 DeepSeek 和阿里云 DashScope API，提供专业、准确的医疗健康咨询服务。

### ✨ 核心亮点

- 🤖 **智能对话**：基于 DeepSeek V4 大模型，支持多轮对话和上下文理解
- 📚 **RAG 增强**：文档向量化检索，提供基于知识库的精准回答
- 🏗️ **微服务架构**：Spring Cloud 生态，支持服务注册、配置中心、网关路由
- 🎨 **现代化 UI**：Vue 3 + Element Plus，响应式设计，支持深色模式
- 🔐 **安全可靠**：JWT 认证、角色权限控制、BCrypt 密码加密
- 📊 **使用统计**：用户使用次数统计、管理员数据分析
- 🌐 **流式响应**：支持 SSE 流式输出，实时展示 AI 回复

---

## 🎯 功能特性

### 用户端功能

- ✅ 用户注册、登录、个人信息管理
- ✅ 多轮智能对话，支持上下文理解
- ✅ 会话历史管理（创建、查看、删除）
- ✅ 实时流式响应，打字机效果展示
- ✅ Markdown 渲染，支持代码高亮
- ✅ 深色/浅色主题切换
- ✅ 响应式设计，支持移动端

### 管理员功能

- ✅ 用户管理（查看、编辑、删除用户）
- ✅ 系统提示词配置
- ✅ Few-shot 示例管理
- ✅ 使用统计和数据分析
- ✅ 文档管理（上传、删除医疗文档）

### RAG 文档检索

- ✅ PDF 文档上传和解析
- ✅ 文档自动分块和向量化
- ✅ 基于语义相似度的智能检索
- ✅ 检索结果与 AI 回答融合

---

## 🛠️ 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 基础框架 |
| Spring Cloud | 2021.0.8 | 微服务生态 |
| Spring Cloud Alibaba | 2021.0.5.0 | Nacos 配置中心 |
| MyBatis-Plus | 3.5.3.1 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| JWT | 0.11.5 | 身份认证 |
| Maven | 3.6+ | 项目构建 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5.26 | 渐进式框架 |
| Element Plus | 2.13.1 | UI 组件库 |
| Vite | 7.3.0 | 构建工具 |
| Pinia | 3.0.4 | 状态管理 |
| Vue Router | 4.6.4 | 路由管理 |
| Axios | 1.13.2 | HTTP 客户端 |
| Three.js | 0.183.1 | 3D 可视化 |
| Marked | 15.0.12 | Markdown 解析 |

### AI 服务

| 服务 | 用途 | 说明 |
|------|------|------|
| DeepSeek API | 对话生成 | 支持 V4 Flash 和 V4 Pro 模型 |
| 阿里云 DashScope | 文档向量化 | text-embedding-v4 模型 |

---

## 🚀 快速开始

### 前置要求

确保你的开发环境已安装以下软件：

- **JDK**: 1.8 或更高版本
- **Node.js**: 20.19.0 或更高版本
- **MySQL**: 8.0 或更高版本
- **Maven**: 3.6 或更高版本
- **Nacos**: 2.x（配置中心）

### 1. 克隆项目

```bash
git clone https://github.com/your-username/medical-ai-assistant.git
cd medical-ai-assistant
```

### 2. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source 数据库初始化.sql
```

脚本会自动创建 `medical_ai` 数据库和所有必需的表。

### 3. 配置 Nacos

#### 3.1 启动 Nacos

```bash
# Linux/Mac
cd nacos/bin
sh startup.sh -m standalone

# Windows
cd nacos\bin
startup.cmd -m standalone
```

访问 Nacos 控制台：http://localhost:8848/nacos  
默认账号密码：`nacos` / `nacos`

#### 3.2 导入配置

1. 创建命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
2. 导入配置文件（详见 [microservices/nacos/README.md](microservices/nacos/README.md)）

或使用脚本快速导入：

```bash
cd microservices/nacos
# Linux/Mac
./import-nacos-config.sh
# Windows
import-nacos-config.bat
```

### 4. 配置 API Keys

⚠️ **重要**：你需要配置以下 API Keys 才能使用 AI 功能。

#### 4.1 获取 DeepSeek API Key（必需）

1. 访问 [DeepSeek 平台](https://platform.deepseek.com/)
2. 注册并创建 API Key
3. 在 Nacos 中编辑 `chat-service.yaml`，修改：
   ```yaml
   ai:
     models:
       deepseek-v4-flash:
         key: your-deepseek-api-key-here  # 替换为你的 API Key
   ```

#### 4.2 获取阿里云 DashScope API Key（推荐）

用于文档向量化（RAG 功能）：

1. 访问 [阿里云百炼平台](https://bailian.console.aliyun.com/)
2. 创建 API Key
3. 在 Nacos 中编辑 `chat-service.yaml` 和 `document-service.yaml`，修改：
   ```yaml
   ai:
     embedding:
       api:
         key: your-dashscope-api-key-here  # 替换为你的 API Key
   ```

详细配置说明：[microservices/nacos/API_KEYS_CONFIGURATION.md](microservices/nacos/API_KEYS_CONFIGURATION.md)

### 5. 配置数据库密码

在 Nacos 中编辑 `application-common.yaml`：

```yaml
datasource:
  username: root
  password: your-database-password  # 替换为你的 MySQL 密码
```

### 6. 启动后端服务

按以下顺序启动微服务：

```bash
cd microservices

# 1. 启动 Eureka 服务注册中心
cd eureka-server
mvn spring-boot:run

# 2. 启动网关服务
cd ../gateway-service
mvn spring-boot:run

# 3. 启动用户服务
cd ../user-service
mvn spring-boot:run

# 4. 启动聊天服务
cd ../chat-service
mvn spring-boot:run

# 5. 启动文档服务（可选，如需 RAG 功能）
cd ../document-service
mvn spring-boot:run
```

或使用 IDE（IntelliJ IDEA / Eclipse）分别启动各个服务。

### 7. 启动前端

```bash
cd agent/frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

访问：http://localhost:5173

### 8. 登录系统

默认管理员账号（首次启动自动创建）：
- 用户名：`lisi`
- 密码：`123456`

⚠️ **生产环境请立即修改默认密码！**

---

## 📁 项目结构

```
medical-ai-assistant/
├── agent/                          # 前端项目
│   └── frontend/                   # Vue 3 前端应用
│       ├── src/
│       │   ├── api/               # API 接口
│       │   ├── components/        # Vue 组件
│       │   ├── router/            # 路由配置
│       │   ├── stores/            # Pinia 状态管理
│       │   ├── utils/             # 工具函数
│       │   └── views/             # 页面视图
│       ├── public/                # 静态资源
│       └── package.json           # 前端依赖
│
├── microservices/                  # 后端微服务
│   ├── eureka-server/             # 服务注册中心
│   ├── gateway-service/           # API 网关
│   ├── user-service/              # 用户服务
│   ├── chat-service/              # 聊天服务
│   ├── document-service/          # 文档服务
│   ├── session-service/           # 会话服务
│   ├── analytics-service/         # 分析服务
│   ├── common/                    # 公共模块
│   ├── nacos/                     # Nacos 配置
│   │   ├── configs/               # 配置文件
│   │   └── README.md              # Nacos 配置指南
│   ├── docker-compose.yml         # Docker 编排
│   └── pom.xml                    # Maven 父 POM
│
├── 数据库初始化.sql                 # 数据库初始化脚本
├── README.md                       # 项目说明（本文件）
└── LICENSE                         # 开源许可证
```

---

## ⚙️ 配置说明

### 环境变量配置（推荐）

为了安全起见，建议使用环境变量管理敏感信息：

```bash
# 数据库配置
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=medical_ai
export DB_USERNAME=root
export DB_PASSWORD=your-password

# API Keys
export DEEPSEEK_API_KEY=your-deepseek-key
export DASHSCOPE_API_KEY=your-dashscope-key

# JWT 配置
export JWT_SECRET=your-jwt-secret-key
export JWT_EXPIRATION=604800000
```

### 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| Eureka Server | 8761 | 服务注册中心 |
| Gateway | 8080 | API 网关 |
| User Service | 8081 | 用户服务 |
| Chat Service | 8082 | 聊天服务 |
| Document Service | 8083 | 文档服务 |
| Session Service | 8084 | 会话服务 |
| Frontend | 5173 | 前端开发服务器 |
| Nacos | 8848 | 配置中心 |

### API 接口

所有 API 请求通过网关访问：`http://localhost:8080/api`

#### 用户相关
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息

#### 聊天相关
- `POST /api/chat/send` - 发送消息（流式响应）
- `GET /api/chat/sessions` - 获取会话列表
- `GET /api/chat/history/{sessionId}` - 获取会话历史

#### 文档相关
- `POST /api/document/upload` - 上传文档
- `GET /api/document/list` - 获取文档列表
- `DELETE /api/document/{id}` - 删除文档

详细 API 文档请参考各服务的 Controller 层代码。

---

## 🐳 Docker 部署

### 使用 Docker Compose

```bash
cd microservices

# 构建并启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

`docker-compose.yml` 包含以下服务：
- MySQL 数据库
- Eureka 服务注册中心
- Gateway 网关
- User Service
- Chat Service
- Document Service

---

## 🔧 开发指南

### 后端开发

1. **添加新的微服务**
   - 在 `microservices/` 下创建新模块
   - 在父 `pom.xml` 中添加 module
   - 配置 Nacos 和 Eureka

2. **数据库迁移**
   - 修改 `数据库初始化.sql`
   - 或使用 Flyway/Liquibase 进行版本管理

3. **API 开发规范**
   - 使用 RESTful 风格
   - 统一返回格式（Result 类）
   - 异常统一处理

### 前端开发

1. **添加新页面**
   - 在 `src/views/` 创建 Vue 组件
   - 在 `src/router/` 配置路由

2. **状态管理**
   - 使用 Pinia 管理全局状态
   - Store 文件放在 `src/stores/`

3. **API 调用**
   - 在 `src/api/` 中定义接口
   - 使用 Axios 实例统一处理

### 代码规范

- **Java**: 遵循阿里巴巴 Java 开发手册
- **Vue**: 遵循 Vue 官方风格指南
- **Git**: 使用语义化提交信息（Conventional Commits）

---

## 🧪 测试

### 后端测试

```bash
cd microservices
mvn test
```

### 前端测试

```bash
cd agent/frontend
npm run test
```

---

## 📊 性能优化

- ✅ 数据库连接池优化（HikariCP）
- ✅ Redis 缓存（会话、用户信息）
- ✅ 流式响应减少等待时间
- ✅ 前端虚拟滚动（长对话列表）
- ✅ 静态资源 CDN 加速
- ✅ Gzip 压缩

---

## 🔐 安全建议

### 生产环境必做

1. **修改默认密码**
   - 数据库 root 密码
   - Nacos 管理员密码
   - 默认用户密码

2. **更换密钥**
   - 生成强随机 JWT Secret
   - 定期轮换 API Keys

3. **启用 HTTPS**
   - 配置 SSL 证书
   - 强制 HTTPS 访问

4. **限流和防护**
   - 配置 API 限流
   - 启用 SQL 注入防护
   - XSS 防护

5. **日志和监控**
   - 配置日志收集
   - 设置告警规则
   - 定期安全审计

---

## 🐛 常见问题

### 1. 服务启动失败

**问题**：服务无法连接到 Nacos  
**解决**：
- 确认 Nacos 已启动
- 检查 `bootstrap.yml` 中的 Nacos 地址
- 确认命名空间 ID 正确

### 2. 数据库连接失败

**问题**：`Access denied for user 'root'@'localhost'`  
**解决**：
- 检查数据库密码配置
- 确认 MySQL 服务已启动
- 检查数据库用户权限

### 3. API Key 无效

**问题**：AI 对话返回 401 错误  
**解决**：
- 确认 API Key 已正确配置
- 检查 API Key 是否过期
- 确认账户余额充足

### 4. 前端无法访问后端

**问题**：CORS 跨域错误  
**解决**：
- 检查网关 CORS 配置
- 确认前端 API 地址正确
- 检查网络防火墙设置

### 5. 文档上传失败

**问题**：文件大小超限  
**解决**：
- 修改 `spring.servlet.multipart.max-file-size`
- 调整网关 `max-in-memory-size`
- 检查磁盘空间

---

## 📝 更新日志

### v1.0.0 (2026-05-31)

- ✨ 初始版本发布
- ✅ 完整的微服务架构
- ✅ AI 对话功能
- ✅ RAG 文档检索
- ✅ 用户管理系统
- ✅ 管理员后台

---

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

### 贡献规范

- 代码需通过所有测试
- 遵循项目代码规范
- 提交信息清晰明确
- 更新相关文档

---

## 📄 开源许可

本项目采用 [MIT License](LICENSE) 开源协议。

---

## 👥 作者

- **Your Name** - *Initial work* - [YourGitHub](https://github.com/your-username)

---

## 🙏 致谢

感谢以下开源项目和服务：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [DeepSeek](https://www.deepseek.com/)
- [阿里云百炼](https://bailian.console.aliyun.com/)
- [Nacos](https://nacos.io/)

---

## 📞 联系方式

- 项目主页：https://github.com/your-username/medical-ai-assistant
- 问题反馈：https://github.com/your-username/medical-ai-assistant/issues
- 邮箱：your-email@example.com

---

## ⚠️ 免责声明

本系统提供的医疗健康建议仅供参考，不能替代专业医疗诊断。如有严重症状或紧急情况，请及时就医或拨打急救电话。

---

<div align="center">

**如果这个项目对你有帮助，请给一个 ⭐️ Star！**

Made with ❤️ by [Your Name]

</div>

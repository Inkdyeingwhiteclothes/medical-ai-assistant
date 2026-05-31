# Nacos 配置快速参考

## 🎯 核心信息

```
命名空间 ID: 17a13ffb-d917-4412-a95d-a99eb0ca921e
Group: DEFAULT_GROUP
格式: YAML
```

## 📋 配置文件清单

| # | Data ID | 说明 |
|---|---------|------|
| 1 | application-common.yaml | 公共配置（数据库、JWT、Eureka） |
| 2 | gateway-service.yaml | 网关路由配置 |
| 3 | user-service.yaml | 用户服务配置 |
| 4 | chat-service.yaml | 聊天服务配置（含 AI API） |
| 5 | document-service.yaml | 文档服务配置 |

## 🚀 三种导入方式

### 方式一：手动导入（最简单）
1. 访问 http://localhost:8848/nacos
2. 选择命名空间 `17a13ffb-d917-4412-a95d-a99eb0ca921e`
3. 点击"+" 创建配置
4. 从 `configs/` 目录复制内容

### 方式二：脚本导入（最快）
```bash
# Linux/Mac
./import-nacos-config.sh

# Windows
import-nacos-config.bat
```

### 方式三：API 导入（最灵活）
```bash
curl -X POST 'http://localhost:8848/nacos/v1/cs/configs' \
  -d 'dataId=application-common.yaml' \
  -d 'group=DEFAULT_GROUP' \
  -d 'tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e' \
  -d 'type=yaml' \
  --data-urlencode 'content=<配置内容>'
```

## 🔐 必须修改的配置

### application-common.yaml
```yaml
datasource:
  password: YOUR_PASSWORD  # 数据库密码

jwt:
  secret: YOUR_SECRET_KEY  # JWT 密钥（至少32位）
```

### chat-service.yaml
```yaml
ai:
  api:
    key: YOUR_DEEPSEEK_KEY  # DeepSeek API Key
  embedding:
    api:
      key: YOUR_OPENAI_KEY  # OpenAI API Key
```

### document-service.yaml
```yaml
ai:
  embedding:
    api:
      key: YOUR_OPENAI_KEY  # OpenAI API Key
```

## ✅ 验证步骤

1. **检查配置列表**
   - 登录 Nacos 控制台
   - 应该看到 5 个配置文件

2. **查看配置内容**
   - 点击"详情"按钮
   - 确认内容正确

3. **测试服务启动**
   - 启动任意服务
   - 查看日志中的配置加载信息

## 📝 配置引用语法

在服务配置中引用公共配置：
```yaml
spring:
  datasource:
    url: ${datasource.url}
    username: ${datasource.username}
    password: ${datasource.password}
```

## 🔄 配置刷新

修改 Nacos 配置后：
- 服务会自动刷新（需要 `@RefreshScope` 注解）
- 无需重启服务

## 🐛 常见问题

### 配置无法加载
```
原因：命名空间 ID 错误
解决：确认使用 17a13ffb-d917-4412-a95d-a99eb0ca921e
```

### 服务启动失败
```
原因：Nacos 未启动
解决：启动 Nacos (sh startup.sh -m standalone)
```

### 配置不生效
```
原因：Data ID 或 Group 不匹配
解决：检查 bootstrap.yml 配置
```

## 📞 获取帮助

- 详细指南：[NACOS_CONFIG_GUIDE.md](NACOS_CONFIG_GUIDE.md)
- 导入说明：[IMPORT_INSTRUCTIONS.md](IMPORT_INSTRUCTIONS.md)
- Nacos 官方文档：https://nacos.io/

## 🎉 完成检查

- [ ] 5 个配置文件已创建
- [ ] 敏感信息已修改
- [ ] 服务可以正常启动
- [ ] 配置可以正常加载

---

**配置完成后，你的微服务将使用 Nacos 作为配置中心！** 🚀

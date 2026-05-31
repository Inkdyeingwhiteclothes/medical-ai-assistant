# Nacos 连接测试和故障排查指南

## 📋 Nacos 连接信息

```yaml
Nacos 地址: localhost:8848
命名空间 ID: 17a13ffb-d917-4412-a95d-a99eb0ca921e
Group: DEFAULT_GROUP
控制台地址: http://localhost:8848/nacos
```

---

## 🔍 第一步：检查 Nacos 是否启动

### Windows

```bash
# 检查 Nacos 进程是否运行
tasklist | findstr "java"

# 检查端口 8848 是否被占用
netstat -ano | findstr "8848"
```

### Linux/Mac

```bash
# 检查 Nacos 进程是否运行
ps -ef | grep nacos

# 检查端口 8848 是否被占用
netstat -tuln | grep 8848
# 或者
lsof -i :8848
```

### 如果 Nacos 未启动，启动 Nacos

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

---

## 🧪 第二步：测试 Nacos 连接

### 1. 浏览器测试

访问 Nacos 控制台：
```
http://localhost:8848/nacos
```

- 默认用户名：`nacos`
- 默认密码：`nacos`

如果能正常访问登录页面，说明 Nacos 已启动。

### 2. API 测试

```bash
# 测试 Nacos 健康检查接口
curl http://localhost:8848/nacos/v1/console/health/readiness

# 预期响应
# "ok"
```

### 3. 测试命名空间是否存在

```bash
# 获取所有命名空间
curl -X GET "http://localhost:8848/nacos/v1/console/namespaces"
```

查看响应中是否包含命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`

---

## 📝 第三步：验证配置文件是否已导入

### 方式一：通过控制台检查

1. 访问：http://localhost:8848/nacos/#/configurationManagement?serverId=center&group=&dataId=&namespace=17a13ffb-d917-4412-a95d-a99eb0ca921e
2. 登录后，应该看到以下 5 个配置文件：
   - application-common.yaml
   - gateway-service.yaml
   - user-service.yaml
   - chat-service.yaml
   - document-service.yaml

### 方式二：通过 API 检查

```bash
# 检查 application-common.yaml 是否存在
curl -X GET "http://localhost:8848/nacos/v1/cs/configs?dataId=application-common.yaml&group=DEFAULT_GROUP&tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e"

# 检查 gateway-service.yaml 是否存在
curl -X GET "http://localhost:8848/nacos/v1/cs/configs?dataId=gateway-service.yaml&group=DEFAULT_GROUP&tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e"

# 检查 user-service.yaml 是否存在
curl -X GET "http://localhost:8848/nacos/v1/cs/configs?dataId=user-service.yaml&group=DEFAULT_GROUP&tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e"

# 检查 chat-service.yaml 是否存在
curl -X GET "http://localhost:8848/nacos/v1/cs/configs?dataId=chat-service.yaml&group=DEFAULT_GROUP&tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e"

# 检查 document-service.yaml 是否存在
curl -X GET "http://localhost:8848/nacos/v1/cs/configs?dataId=document-service.yaml&group=DEFAULT_GROUP&tenant=17a13ffb-d917-4412-a95d-a99eb0ca921e"
```

如果返回配置内容，说明配置已导入；如果返回空或错误，说明配置未导入。

---

## 🔧 第四步：测试服务连接 Nacos

### 1. 启动一个服务测试

```bash
cd microservices/gateway-service
mvn spring-boot:run
```

### 2. 查看启动日志

**成功的日志应该包含：**

```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-application-common.yaml'}]
Located property source: [BootstrapPropertySource {name='bootstrapProperties-gateway-service.yaml'}]
```

**如果看到以下错误：**

```
connect to nacos server: [localhost:8848] failed
```

说明无法连接到 Nacos，请检查：
1. Nacos 是否已启动
2. 端口 8848 是否被占用
3. 防火墙是否阻止连接

---

## ❌ 常见问题和解决方案

### 问题 1: 无法访问 Nacos 控制台

**症状：**
- 浏览器访问 http://localhost:8848/nacos 无响应
- 或显示"无法访问此网站"

**解决方案：**

1. **检查 Nacos 是否启动**
   ```bash
   # Windows
   tasklist | findstr "java"
   
   # Linux/Mac
   ps -ef | grep nacos
   ```

2. **检查 Nacos 日志**
   ```bash
   # 查看启动日志
   # Windows
   type nacos\logs\start.out
   
   # Linux/Mac
   tail -f nacos/logs/start.out
   ```

3. **重启 Nacos**
   ```bash
   # Windows
   cd nacos\bin
   shutdown.cmd
   startup.cmd -m standalone
   
   # Linux/Mac
   cd nacos/bin
   sh shutdown.sh
   sh startup.sh -m standalone
   ```

### 问题 2: 命名空间不存在

**症状：**
- 控制台找不到命名空间 `17a13ffb-d917-4412-a95d-a99eb0ca921e`

**解决方案：**

1. **手动创建命名空间**
   - 访问 Nacos 控制台
   - 点击"命名空间"
   - 点击"新建命名空间"
   - 命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
   - 命名空间名：`microservices`
   - 点击"确定"

2. **或者通过 API 创建**
   ```bash
   curl -X POST "http://localhost:8848/nacos/v1/console/namespaces" \
     -d "customNamespaceId=17a13ffb-d917-4412-a95d-a99eb0ca921e" \
     -d "namespaceName=microservices" \
     -d "namespaceDesc=Microservices namespace"
   ```

### 问题 3: 配置文件未导入

**症状：**
- 服务启动时报错：`config data not found`
- 或日志中没有 `Located property source` 信息

**解决方案：**

1. **手动导入配置文件**
   - 访问 Nacos 控制台
   - 选择命名空间：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
   - 点击"配置管理" -> "配置列表" -> "+"
   - 依次创建 5 个配置文件（从 `microservices/nacos/configs/` 复制内容）

2. **或者使用导入脚本**
   ```bash
   # Windows
   cd microservices\nacos
   import-nacos-config.bat
   
   # Linux/Mac
   cd microservices/nacos
   chmod +x import-nacos-config.sh
   ./import-nacos-config.sh
   ```

### 问题 4: 服务无法连接 Nacos

**症状：**
- 服务启动时报错：`connect to nacos server failed`

**解决方案：**

1. **检查 Nacos 地址配置**
   - 确认 `bootstrap.yml` 中的 `server-addr` 是否正确
   - 如果 Nacos 不在本机，需要修改为实际 IP 地址

2. **检查网络连接**
   ```bash
   # 测试网络连接
   ping localhost
   telnet localhost 8848
   ```

3. **检查防火墙**
   - Windows：关闭防火墙或添加端口 8848 例外
   - Linux：`sudo ufw allow 8848`

4. **检查 Nacos 配置**
   - 查看 `nacos/conf/application.properties`
   - 确认端口配置：`server.port=8848`

### 问题 5: 配置刷新不生效

**症状：**
- 在 Nacos 修改配置后，服务没有自动刷新

**解决方案：**

1. **检查配置刷新是否启用**
   - 确认 `bootstrap.yml` 中 `refresh: true`

2. **重启服务**
   - 如果配置刷新不生效，可以重启服务

3. **检查日志**
   - 查看服务日志中是否有配置刷新的信息

---

## ✅ 完整测试流程

### 1. 启动 Nacos

```bash
# Windows
cd nacos\bin
startup.cmd -m standalone

# Linux/Mac
cd nacos/bin
sh startup.sh -m standalone
```

### 2. 验证 Nacos 启动成功

```bash
# 测试健康检查
curl http://localhost:8848/nacos/v1/console/health/readiness

# 预期响应：ok
```

### 3. 访问 Nacos 控制台

```
http://localhost:8848/nacos
用户名：nacos
密码：nacos
```

### 4. 创建命名空间（如果不存在）

- 命名空间 ID：`17a13ffb-d917-4412-a95d-a99eb0ca921e`
- 命名空间名：`microservices`

### 5. 导入配置文件

访问：http://localhost:8848/nacos/#/configurationManagement?serverId=center&group=&dataId=&namespace=17a13ffb-d917-4412-a95d-a99eb0ca921e

依次创建 5 个配置文件：
1. application-common.yaml
2. gateway-service.yaml
3. user-service.yaml
4. chat-service.yaml
5. document-service.yaml

### 6. 修改配置中的敏感信息

- **application-common.yaml**：数据库密码、JWT 密钥
- **chat-service.yaml**：阿里云 API Key
- **document-service.yaml**：阿里云 API Key

### 7. 启动服务测试

```bash
# 启动 Gateway Service
cd microservices/gateway-service
mvn spring-boot:run
```

查看日志，应该看到：
```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-application-common.yaml'}]
Located property source: [BootstrapPropertySource {name='bootstrapProperties-gateway-service.yaml'}]
```

---

## 📞 需要帮助？

如果按照以上步骤仍然无法连接 Nacos，请提供以下信息：

1. Nacos 启动日志（`nacos/logs/start.out`）
2. 服务启动日志
3. 错误信息截图
4. 操作系统版本
5. Java 版本

---

**祝你配置顺利！** 🚀

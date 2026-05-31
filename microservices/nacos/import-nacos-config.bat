@echo off
chcp 65001 >nul

REM Nacos 配置导入脚本 (Windows)
REM 使用方法: import-nacos-config.bat

set NACOS_SERVER=http://localhost:8848
set NAMESPACE=17a13ffb-d917-4412-a95d-a99eb0ca921e
set GROUP=DEFAULT_GROUP
set CONFIG_DIR=configs

echo =========================================
echo Nacos 配置导入工具
echo =========================================
echo.
echo Nacos 服务器: %NACOS_SERVER%
echo 命名空间: %NAMESPACE%
echo Group: %GROUP%
echo.

echo 检查 Nacos 服务器连接...
curl -s "%NACOS_SERVER%/nacos/" >nul 2>&1
if errorlevel 1 (
    echo ❌ 无法连接到 Nacos 服务器: %NACOS_SERVER%
    echo 请确保 Nacos 已启动
    pause
    exit /b 1
)
echo ✅ Nacos 服务器连接正常
echo.

echo 开始导入配置文件...
echo.

REM 导入 application-common.yaml
echo 导入配置: application-common.yaml
curl -X POST "%NACOS_SERVER%/nacos/v1/cs/configs" ^
  -d "dataId=application-common.yaml" ^
  -d "group=%GROUP%" ^
  -d "tenant=%NAMESPACE%" ^
  -d "type=yaml" ^
  --data-urlencode "content@%CONFIG_DIR%/application-common.yaml"
echo.

REM 导入 gateway-service.yaml
echo 导入配置: gateway-service.yaml
curl -X POST "%NACOS_SERVER%/nacos/v1/cs/configs" ^
  -d "dataId=gateway-service.yaml" ^
  -d "group=%GROUP%" ^
  -d "tenant=%NAMESPACE%" ^
  -d "type=yaml" ^
  --data-urlencode "content@%CONFIG_DIR%/gateway-service.yaml"
echo.

REM 导入 user-service.yaml
echo 导入配置: user-service.yaml
curl -X POST "%NACOS_SERVER%/nacos/v1/cs/configs" ^
  -d "dataId=user-service.yaml" ^
  -d "group=%GROUP%" ^
  -d "tenant=%NAMESPACE%" ^
  -d "type=yaml" ^
  --data-urlencode "content@%CONFIG_DIR%/user-service.yaml"
echo.

REM 导入 chat-service.yaml
echo 导入配置: chat-service.yaml
curl -X POST "%NACOS_SERVER%/nacos/v1/cs/configs" ^
  -d "dataId=chat-service.yaml" ^
  -d "group=%GROUP%" ^
  -d "tenant=%NAMESPACE%" ^
  -d "type=yaml" ^
  --data-urlencode "content@%CONFIG_DIR%/chat-service.yaml"
echo.

REM 导入 document-service.yaml
echo 导入配置: document-service.yaml
curl -X POST "%NACOS_SERVER%/nacos/v1/cs/configs" ^
  -d "dataId=document-service.yaml" ^
  -d "group=%GROUP%" ^
  -d "tenant=%NAMESPACE%" ^
  -d "type=yaml" ^
  --data-urlencode "content@%CONFIG_DIR%/document-service.yaml"
echo.

echo =========================================
echo 配置导入完成！
echo =========================================
echo.
echo 请访问 Nacos 控制台验证:
echo %NACOS_SERVER%/nacos/
echo.
echo 命名空间: %NAMESPACE%
echo Group: %GROUP%
echo.
pause

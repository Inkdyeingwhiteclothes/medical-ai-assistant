#!/bin/bash

# Nacos 配置导入脚本
# 使用方法: ./import-nacos-config.sh

NACOS_SERVER="http://localhost:8848"
NAMESPACE="17a13ffb-d917-4412-a95d-a99eb0ca921e"
GROUP="DEFAULT_GROUP"
CONFIG_DIR="configs"

echo "========================================="
echo "Nacos 配置导入工具"
echo "========================================="
echo ""
echo "Nacos 服务器: $NACOS_SERVER"
echo "命名空间: $NAMESPACE"
echo "Group: $GROUP"
echo ""

# 检查 Nacos 是否可访问
echo "检查 Nacos 服务器连接..."
if ! curl -s "$NACOS_SERVER/nacos/" > /dev/null; then
    echo "❌ 无法连接到 Nacos 服务器: $NACOS_SERVER"
    echo "请确保 Nacos 已启动"
    exit 1
fi
echo "✅ Nacos 服务器连接正常"
echo ""

# 导入配置函数
import_config() {
    local file=$1
    local dataId=$(basename "$file")
    
    echo "导入配置: $dataId"
    
    response=$(curl -s -w "\n%{http_code}" -X POST "${NACOS_SERVER}/nacos/v1/cs/configs" \
      -d "dataId=${dataId}" \
      -d "group=${GROUP}" \
      -d "tenant=${NAMESPACE}" \
      -d "type=yaml" \
      --data-urlencode "content=$(cat $file)")
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n-1)
    
    if [ "$http_code" = "200" ] && [ "$body" = "true" ]; then
        echo "✅ $dataId 导入成功"
    else
        echo "❌ $dataId 导入失败 (HTTP $http_code)"
        echo "   响应: $body"
    fi
    echo ""
}

# 导入所有配置文件
echo "开始导入配置文件..."
echo ""

import_config "$CONFIG_DIR/application-common.yaml"
import_config "$CONFIG_DIR/gateway-service.yaml"
import_config "$CONFIG_DIR/user-service.yaml"
import_config "$CONFIG_DIR/chat-service.yaml"
import_config "$CONFIG_DIR/document-service.yaml"

echo "========================================="
echo "配置导入完成！"
echo "========================================="
echo ""
echo "请访问 Nacos 控制台验证:"
echo "$NACOS_SERVER/nacos/"
echo ""
echo "命名空间: $NAMESPACE"
echo "Group: $GROUP"
echo ""

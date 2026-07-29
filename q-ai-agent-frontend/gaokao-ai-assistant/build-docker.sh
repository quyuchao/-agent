#!/bin/bash
# 高考AI助手前端 Docker 构建脚本
# 确保在正确的目录执行构建

set -e

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "========== 构建高考AI助手前端 Docker 镜像 =========="
echo "工作目录: $SCRIPT_DIR"

# 进入项目目录
cd "$SCRIPT_DIR"

# 检查必要文件是否存在
if [ ! -f "Dockerfile" ]; then
    echo "错误: 找不到 Dockerfile"
    exit 1
fi

if [ ! -f "nginx.conf" ]; then
    echo "错误: 找不到 nginx.conf"
    exit 1
fi

if [ ! -f "package.json" ]; then
    echo "错误: 找不到 package.json"
    exit 1
fi

echo "✓ 所有必要文件已找到"

# 构建 Docker 镜像
IMAGE_NAME="${1:-gaokao-ai-assistant}"
IMAGE_TAG="${2:-latest}"

echo ""
echo "开始构建镜像: $IMAGE_NAME:$IMAGE_TAG"
docker build -t "$IMAGE_NAME:$IMAGE_TAG" .

echo ""
echo "========== 构建完成 =========="
echo "镜像: $IMAGE_NAME:$IMAGE_TAG"
docker images "$IMAGE_NAME:$IMAGE_TAG"

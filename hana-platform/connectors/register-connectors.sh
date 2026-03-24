#!/bin/bash
# 注册所有 Debezium Connector 到 Kafka Connect
# 使用前确保 kafka-connect 容器已启动并就绪
# 用法：bash register-connectors.sh

KAFKA_CONNECT_URL="http://localhost:8083"
DIR="$(cd "$(dirname "$0")" && pwd)"

wait_for_connect() {
  echo "等待 Kafka Connect 就绪..."
  for i in $(seq 1 20); do
    if curl -s "$KAFKA_CONNECT_URL/connectors" > /dev/null 2>&1; then
      echo "Kafka Connect 已就绪"
      return 0
    fi
    sleep 3
  done
  echo "Kafka Connect 未就绪，退出"
  exit 1
}

register_connector() {
  local file=$1
  local name=$(python3 -c "import json,sys; print(json.load(open('$file'))['name'])" 2>/dev/null || jq -r '.name' "$file")
  echo "注册 connector: $name"
  # 如已存在则先删除
  curl -s -X DELETE "$KAFKA_CONNECT_URL/connectors/$name" > /dev/null 2>&1
  sleep 1
  result=$(curl -s -o /tmp/connector_resp.txt -w "%{http_code}" \
    -X POST "$KAFKA_CONNECT_URL/connectors" \
    -H "Content-Type: application/json" \
    -d @"$file")
  if [ "$result" = "201" ] || [ "$result" = "200" ]; then
    echo "  ✓ $name 注册成功"
  else
    echo "  ✗ $name 注册失败 (HTTP $result)"
    cat /tmp/connector_resp.txt
  fi
}

wait_for_connect

for json_file in "$DIR"/*.json; do
  register_connector "$json_file"
  sleep 1
done

echo ""
echo "当前所有 Connector 状态："
curl -s "$KAFKA_CONNECT_URL/connectors?expand=status" | python3 -c "
import json,sys
data = json.load(sys.stdin)
for name, info in data.items():
    state = info.get('status', {}).get('connector', {}).get('state', 'UNKNOWN')
    print(f'  {name}: {state}')
" 2>/dev/null || curl -s "$KAFKA_CONNECT_URL/connectors"

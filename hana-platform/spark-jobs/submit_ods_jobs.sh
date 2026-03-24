#!/bin/bash
# ============================================================
# 提交 ODS 层 Spark Structured Streaming 任务到 Spark 集群
# 用法：bash submit_ods_jobs.sh [user|order|product|all]
# ============================================================

SPARK_MASTER="spark://spark-master:7077"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# Spark 需要的 Kafka connector jar（从 Maven 获取或放到此目录）
KAFKA_JAR="org.apache.spark:spark-sql-kafka-0-10_2.12:3.5.0"

submit_job() {
    local app_name=$1
    local script=$2
    echo "================================================"
    echo "提交任务: $app_name"
    echo "脚本: $script"
    echo "================================================"
    docker exec spark-master /opt/spark/bin/spark-submit \
        --master "$SPARK_MASTER" \
        --deploy-mode client \
        --packages "$KAFKA_JAR" \
        --conf spark.sql.shuffle.partitions=4 \
        --conf spark.streaming.stopGracefullyOnShutdown=true \
        "/opt/spark-jobs/$(basename $script)" &
    echo "任务 $app_name 已后台提交，PID=$!"
}

# 将脚本复制到 spark-master 容器
copy_scripts() {
    echo "同步脚本到 spark-master 容器..."
    docker exec spark-master mkdir -p /opt/spark-jobs
    for f in "$SCRIPT_DIR"/*.py; do
        docker cp "$f" spark-master:/opt/spark-jobs/
    done
    echo "脚本同步完成"
}

copy_scripts

case "${1:-all}" in
    user)
        submit_job "ODS_User" "$SCRIPT_DIR/ods_user_kafka_to_hdfs.py"
        ;;
    order)
        submit_job "ODS_Order" "$SCRIPT_DIR/ods_order_kafka_to_hdfs.py"
        ;;
    product)
        submit_job "ODS_Product" "$SCRIPT_DIR/ods_product_kafka_to_hdfs.py"
        ;;
    all)
        submit_job "ODS_User"    "$SCRIPT_DIR/ods_user_kafka_to_hdfs.py"
        submit_job "ODS_Order"   "$SCRIPT_DIR/ods_order_kafka_to_hdfs.py"
        submit_job "ODS_Product" "$SCRIPT_DIR/ods_product_kafka_to_hdfs.py"
        ;;
    *)
        echo "用法: $0 [user|order|product|all]"
        exit 1
        ;;
esac

echo ""
echo "所有任务已提交，查看状态：http://localhost:8080"
echo "查看 Spark 日志：docker logs spark-master"

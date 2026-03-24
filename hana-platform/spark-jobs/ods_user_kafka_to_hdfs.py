#!/usr/bin/env python3
"""
ODS层：Kafka(user) → HDFS

零点漂移解决方案：
  - 使用 Debezium payload.ts_ms（事件时间，MySQL binlog 时间戳）做日期分区
  - 而非 Spark 处理时间，确保跨零点的数据落到正确的业务日期分区
  - 使用 Watermark 处理迟到数据（允许最多 2 小时延迟）

输出路径：hdfs://namenode:8020/hana/ods/user/dt=yyyy-MM-dd/
"""

from pyspark.sql import SparkSession
from pyspark.sql.functions import (
    col, from_json, get_json_object, to_date, to_timestamp,
    from_unixtime, coalesce, lit, when
)
from pyspark.sql.types import (
    StructType, StructField, StringType, LongType, IntegerType
)

KAFKA_BOOTSTRAP = "kafka:29092"
KAFKA_TOPIC = "user"
HDFS_OUTPUT = "hdfs://namenode:8020/hana/ods/user"
CHECKPOINT = "hdfs://namenode:8020/hana/checkpoint/ods_user"

# Debezium after 字段 schema
AFTER_SCHEMA = StructType([
    StructField("id",          LongType(),   True),
    StructField("username",    StringType(), True),
    StructField("nickname",    StringType(), True),
    StructField("password",    StringType(), True),
    StructField("phone",       StringType(), True),
    StructField("email",       StringType(), True),
    StructField("head_img",    StringType(), True),
    StructField("create_time", LongType(),   True),  # MySQL datetime → ms epoch
    StructField("update_time", LongType(),   True),
])


def main():
    spark = SparkSession.builder \
        .appName("ODS_User_Kafka2HDFS") \
        .config("spark.sql.shuffle.partitions", "4") \
        .config("spark.sql.streaming.checkpointLocation", CHECKPOINT) \
        .getOrCreate()

    spark.sparkContext.setLogLevel("WARN")

    # 1. 读 Kafka
    raw = spark.readStream \
        .format("kafka") \
        .option("kafka.bootstrap.servers", KAFKA_BOOTSTRAP) \
        .option("subscribe", KAFKA_TOPIC) \
        .option("startingOffsets", "earliest") \
        .option("failOnDataLoss", "false") \
        .load()

    # 2. 解析 Debezium JSON
    payload_str = raw.selectExpr("CAST(value AS STRING) as json_str")

    parsed = payload_str.select(
        get_json_object(col("json_str"), "$.payload.op").alias("op"),
        # 事件时间：Debezium ts_ms 是 binlog 写入时间（毫秒），用于解决零点漂移
        (get_json_object(col("json_str"), "$.payload.ts_ms").cast(LongType()) / 1000)
            .alias("event_ts"),
        from_json(
            get_json_object(col("json_str"), "$.payload.after"),
            AFTER_SCHEMA
        ).alias("after")
    ).filter(col("op").isin("c", "u", "r"))  # 忽略删除事件

    # 3. 展平字段 + 计算业务日期分区（用事件时间，非处理时间）
    #    零点漂移核心：dt 来自 event_ts（binlog时间），而非 current_date()
    flat = parsed.select(
        col("after.id").alias("id"),
        col("after.username").alias("username"),
        col("after.nickname").alias("nickname"),
        col("after.phone").alias("phone"),
        col("after.email").alias("email"),
        col("after.head_img").alias("head_img"),
        # create_time 是 MySQL datetime 对应的毫秒时间戳
        from_unixtime(col("after.create_time") / 1000).alias("create_time"),
        from_unixtime(col("after.update_time") / 1000).alias("update_time"),
        col("op"),
        to_timestamp(from_unixtime(col("event_ts"))).alias("event_time"),
        # 分区列：用事件时间的日期，防止零点漂移
        to_date(from_unixtime(col("event_ts"))).cast(StringType()).alias("dt")
    ) \
    .withWatermark("event_time", "2 hours")  # 允许最多 2 小时迟到数据

    # 4. 写出到 HDFS，按 dt 分区，Parquet 格式
    query = flat.writeStream \
        .format("parquet") \
        .outputMode("append") \
        .option("path", HDFS_OUTPUT) \
        .option("checkpointLocation", CHECKPOINT) \
        .partitionBy("dt") \
        .trigger(processingTime="60 seconds") \
        .start()

    query.awaitTermination()


if __name__ == "__main__":
    main()

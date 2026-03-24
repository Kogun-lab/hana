#!/usr/bin/env python3
"""
ODS层：Kafka(product.*) → HDFS

商品相关 topics：
  - product.sku_info
  - product.base_trademark
  - product.base_category1
  - product.base_category2
  - product.base_category3

零点漂移解决方案：
  - 使用 payload.ts_ms（binlog事件时间）作为分区依据
  - Watermark 2小时，兜底迟到数据

输出路径：hdfs://namenode:8020/hana/ods/{table}/dt=yyyy-MM-dd/
"""

from pyspark.sql import SparkSession
from pyspark.sql.functions import (
    col, get_json_object, to_date, to_timestamp,
    from_unixtime, from_json
)
from pyspark.sql.types import (
    StructType, StructField, StringType, LongType, IntegerType
)

KAFKA_BOOTSTRAP = "kafka:29092"
HDFS_BASE = "hdfs://namenode:8020/hana/ods"
CHECKPOINT_BASE = "hdfs://namenode:8020/hana/checkpoint"

SKU_INFO_SCHEMA = StructType([
    StructField("id",            LongType(),   True),
    StructField("spu_id",        LongType(),   True),
    StructField("price",         StringType(), True),
    StructField("sku_name",      StringType(), True),
    StructField("sku_desc",      StringType(), True),
    StructField("weight",        StringType(), True),
    StructField("tm_id",         LongType(),   True),
    StructField("category3_id",  LongType(),   True),
    StructField("sku_default_img",StringType(),True),
    StructField("is_sale",       IntegerType(),True),
    StructField("create_time",   LongType(),   True),
])

BASE_TRADEMARK_SCHEMA = StructType([
    StructField("id",       LongType(),   True),
    StructField("tm_name",  StringType(), True),
    StructField("logo_url", StringType(), True),
])

BASE_CATEGORY1_SCHEMA = StructType([
    StructField("id",   LongType(),   True),
    StructField("name", StringType(), True),
])

BASE_CATEGORY2_SCHEMA = StructType([
    StructField("id",          LongType(),   True),
    StructField("name",        StringType(), True),
    StructField("category1_id",LongType(),   True),
])

BASE_CATEGORY3_SCHEMA = StructType([
    StructField("id",          LongType(),   True),
    StructField("name",        StringType(), True),
    StructField("category2_id",LongType(),   True),
])

TOPIC_CONFIG = {
    "product.sku_info":        (SKU_INFO_SCHEMA,        "sku_info"),
    "product.base_trademark":  (BASE_TRADEMARK_SCHEMA,  "base_trademark"),
    "product.base_category1":  (BASE_CATEGORY1_SCHEMA,  "base_category1"),
    "product.base_category2":  (BASE_CATEGORY2_SCHEMA,  "base_category2"),
    "product.base_category3":  (BASE_CATEGORY3_SCHEMA,  "base_category3"),
}


def build_stream(spark, topic, schema, table_name):
    raw = spark.readStream \
        .format("kafka") \
        .option("kafka.bootstrap.servers", KAFKA_BOOTSTRAP) \
        .option("subscribe", topic) \
        .option("startingOffsets", "earliest") \
        .option("failOnDataLoss", "false") \
        .load()

    payload_str = raw.selectExpr("CAST(value AS STRING) as json_str")

    parsed = payload_str.select(
        get_json_object(col("json_str"), "$.payload.op").alias("op"),
        # 零点漂移关键：用 binlog 事件时间 ts_ms
        (get_json_object(col("json_str"), "$.payload.ts_ms").cast(LongType()) / 1000)
            .alias("event_ts"),
        from_json(
            get_json_object(col("json_str"), "$.payload.after"),
            schema
        ).alias("after")
    ).filter(col("op").isin("c", "u", "r"))

    field_cols = [col(f"after.{f.name}").alias(f.name) for f in schema.fields]
    flat = parsed.select(
        *field_cols,
        col("op"),
        to_timestamp(from_unixtime(col("event_ts"))).alias("event_time"),
        to_date(from_unixtime(col("event_ts"))).cast(StringType()).alias("dt")
    ).withWatermark("event_time", "2 hours")

    query = flat.writeStream \
        .format("parquet") \
        .outputMode("append") \
        .option("path", f"{HDFS_BASE}/{table_name}") \
        .option("checkpointLocation", f"{CHECKPOINT_BASE}/ods_{table_name}") \
        .partitionBy("dt") \
        .trigger(processingTime="60 seconds") \
        .start()

    return query


def main():
    spark = SparkSession.builder \
        .appName("ODS_Product_Kafka2HDFS") \
        .config("spark.sql.shuffle.partitions", "4") \
        .getOrCreate()

    spark.sparkContext.setLogLevel("WARN")

    queries = []
    for topic, (schema, table_name) in TOPIC_CONFIG.items():
        q = build_stream(spark, topic, schema, table_name)
        queries.append(q)
        print(f"Started stream: {topic} → {HDFS_BASE}/{table_name}")

    for q in queries:
        q.awaitTermination()


if __name__ == "__main__":
    main()

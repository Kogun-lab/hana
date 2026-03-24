#!/usr/bin/env python3
"""
ODS层：Kafka(order.*) → HDFS

订单相关 topics：
  - order.order_info
  - order.order_detail
  - order.cart_info
  - order.payment_info

零点漂移解决方案：
  - 使用 payload.ts_ms（binlog事件时间）作为分区依据
  - Watermark 2小时，兜底迟到数据

输出路径：hdfs://namenode:8020/hana/ods/{table}/dt=yyyy-MM-dd/
"""

from pyspark.sql import SparkSession
from pyspark.sql.functions import (
    col, get_json_object, to_date, to_timestamp,
    from_unixtime, from_json, lit
)
from pyspark.sql.types import (
    StructType, StructField, StringType, LongType,
    IntegerType, DecimalType, DoubleType
)

KAFKA_BOOTSTRAP = "kafka:29092"
HDFS_BASE = "hdfs://namenode:8020/hana/ods"
CHECKPOINT_BASE = "hdfs://namenode:8020/hana/checkpoint"

# -------- Schema 定义 --------

ORDER_INFO_SCHEMA = StructType([
    StructField("id",              LongType(),   True),
    StructField("user_id",         LongType(),   True),
    StructField("total_amount",    StringType(), True),
    StructField("order_status",    StringType(), True),
    StructField("out_trade_no",    StringType(), True),
    StructField("trade_body",      StringType(), True),
    StructField("create_time",     LongType(),   True),
    StructField("operate_time",    LongType(),   True),
    StructField("expire_time",     LongType(),   True),
    StructField("delivery_address",StringType(), True),
    StructField("order_comment",   StringType(), True),
    StructField("province_id",     IntegerType(),True),
    StructField("activity_reduce_amount", StringType(), True),
    StructField("coupon_reduce_amount",   StringType(), True),
    StructField("original_total_amount",  StringType(), True),
    StructField("freight_fee",     StringType(), True),
    StructField("feight_fee_reduce",StringType(),True),
])

ORDER_DETAIL_SCHEMA = StructType([
    StructField("id",           LongType(),   True),
    StructField("order_id",     LongType(),   True),
    StructField("sku_id",       LongType(),   True),
    StructField("sku_name",     StringType(), True),
    StructField("img_url",      StringType(), True),
    StructField("order_price",  StringType(), True),
    StructField("sku_num",      IntegerType(),True),
    StructField("create_time",  LongType(),   True),
    StructField("source_type",  StringType(), True),
    StructField("source_id",    LongType(),   True),
    StructField("split_total_amount",      StringType(), True),
    StructField("split_activity_amount",   StringType(), True),
    StructField("split_coupon_amount",     StringType(), True),
])

CART_INFO_SCHEMA = StructType([
    StructField("id",           LongType(),   True),
    StructField("user_id",      StringType(), True),
    StructField("sku_id",       LongType(),   True),
    StructField("cart_price",   StringType(), True),
    StructField("sku_num",      IntegerType(),True),
    StructField("img_url",      StringType(), True),
    StructField("sku_name",     StringType(), True),
    StructField("is_checked",   IntegerType(),True),
    StructField("create_time",  LongType(),   True),
    StructField("operate_time", LongType(),   True),
    StructField("is_ordered",   IntegerType(),True),
    StructField("order_time",   LongType(),   True),
    StructField("source_type",  StringType(), True),
    StructField("source_id",    LongType(),   True),
])

PAYMENT_INFO_SCHEMA = StructType([
    StructField("id",               LongType(),   True),
    StructField("out_trade_no",      StringType(), True),
    StructField("order_id",          LongType(),   True),
    StructField("user_id",           LongType(),   True),
    StructField("payment_type",      StringType(), True),
    StructField("trade_no",          StringType(), True),
    StructField("total_amount",      StringType(), True),
    StructField("subject",           StringType(), True),
    StructField("payment_status",    StringType(), True),
    StructField("create_time",       LongType(),   True),
    StructField("callback_time",     LongType(),   True),
    StructField("callback_content",  StringType(), True),
])

TOPIC_CONFIG = {
    "order.order_info":    (ORDER_INFO_SCHEMA,    "order_info"),
    "order.order_detail":  (ORDER_DETAIL_SCHEMA,  "order_detail"),
    "order.cart_info":     (CART_INFO_SCHEMA,      "cart_info"),
    "order.payment_info":  (PAYMENT_INFO_SCHEMA,  "payment_info"),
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
        # 零点漂移关键：用 binlog 事件时间 ts_ms 而非处理时间
        (get_json_object(col("json_str"), "$.payload.ts_ms").cast(LongType()) / 1000)
            .alias("event_ts"),
        from_json(
            get_json_object(col("json_str"), "$.payload.after"),
            schema
        ).alias("after")
    ).filter(col("op").isin("c", "u", "r"))

    # 展平 + 附加分区列和事件时间戳（用于 watermark）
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


from pyspark.sql.types import StringType

def main():
    spark = SparkSession.builder \
        .appName("ODS_Order_Kafka2HDFS") \
        .config("spark.sql.shuffle.partitions", "4") \
        .getOrCreate()

    spark.sparkContext.setLogLevel("WARN")

    queries = []
    for topic, (schema, table_name) in TOPIC_CONFIG.items():
        q = build_stream(spark, topic, schema, table_name)
        queries.append(q)
        print(f"Started stream: {topic} → {HDFS_BASE}/{table_name}")

    # 等待所有流
    for q in queries:
        q.awaitTermination()


if __name__ == "__main__":
    main()

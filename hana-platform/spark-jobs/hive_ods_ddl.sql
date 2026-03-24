-- ============================================================
-- Hive ODS 层外部表 DDL
-- 对接 Spark Streaming 写入 HDFS 的 Parquet 分区数据
-- 分区列 dt 来自 Debezium ts_ms（事件时间），解决零点漂移
-- ============================================================

CREATE DATABASE IF NOT EXISTS hana_ods;
USE hana_ods;

-- ==================== 用户域 ====================

CREATE EXTERNAL TABLE IF NOT EXISTS ods_user (
    id          BIGINT,
    username    STRING,
    nickname    STRING,
    phone       STRING,
    email       STRING,
    head_img    STRING,
    create_time STRING,
    update_time STRING,
    op          STRING,
    event_time  TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/user'
TBLPROPERTIES (
    'parquet.compression'='SNAPPY'
);

-- ==================== 订单域 ====================

CREATE EXTERNAL TABLE IF NOT EXISTS ods_order_info (
    id                      BIGINT,
    user_id                 BIGINT,
    total_amount            STRING,
    order_status            STRING,
    out_trade_no            STRING,
    trade_body              STRING,
    create_time             BIGINT,
    operate_time            BIGINT,
    expire_time             BIGINT,
    delivery_address        STRING,
    order_comment           STRING,
    province_id             INT,
    activity_reduce_amount  STRING,
    coupon_reduce_amount    STRING,
    original_total_amount   STRING,
    freight_fee             STRING,
    feight_fee_reduce       STRING,
    op                      STRING,
    event_time              TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/order_info'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_order_detail (
    id                      BIGINT,
    order_id                BIGINT,
    sku_id                  BIGINT,
    sku_name                STRING,
    img_url                 STRING,
    order_price             STRING,
    sku_num                 INT,
    create_time             BIGINT,
    source_type             STRING,
    source_id               BIGINT,
    split_total_amount      STRING,
    split_activity_amount   STRING,
    split_coupon_amount     STRING,
    op                      STRING,
    event_time              TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/order_detail'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_cart_info (
    id           BIGINT,
    user_id      STRING,
    sku_id       BIGINT,
    cart_price   STRING,
    sku_num      INT,
    img_url      STRING,
    sku_name     STRING,
    is_checked   INT,
    create_time  BIGINT,
    operate_time BIGINT,
    is_ordered   INT,
    order_time   BIGINT,
    source_type  STRING,
    source_id    BIGINT,
    op           STRING,
    event_time   TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/cart_info'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_payment_info (
    id               BIGINT,
    out_trade_no     STRING,
    order_id         BIGINT,
    user_id          BIGINT,
    payment_type     STRING,
    trade_no         STRING,
    total_amount     STRING,
    subject          STRING,
    payment_status   STRING,
    create_time      BIGINT,
    callback_time    BIGINT,
    callback_content STRING,
    op               STRING,
    event_time       TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/payment_info'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

-- ==================== 商品域 ====================

CREATE EXTERNAL TABLE IF NOT EXISTS ods_sku_info (
    id              BIGINT,
    spu_id          BIGINT,
    price           STRING,
    sku_name        STRING,
    sku_desc        STRING,
    weight          STRING,
    tm_id           BIGINT,
    category3_id    BIGINT,
    sku_default_img STRING,
    is_sale         INT,
    create_time     BIGINT,
    op              STRING,
    event_time      TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/sku_info'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_base_trademark (
    id       BIGINT,
    tm_name  STRING,
    logo_url STRING,
    op       STRING,
    event_time TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/base_trademark'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_base_category1 (
    id   BIGINT,
    name STRING,
    op   STRING,
    event_time TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/base_category1'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_base_category2 (
    id           BIGINT,
    name         STRING,
    category1_id BIGINT,
    op           STRING,
    event_time   TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/base_category2'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

CREATE EXTERNAL TABLE IF NOT EXISTS ods_base_category3 (
    id           BIGINT,
    name         STRING,
    category2_id BIGINT,
    op           STRING,
    event_time   TIMESTAMP
)
PARTITIONED BY (dt STRING)
STORED AS PARQUET
LOCATION 'hdfs://namenode:8020/hana/ods/base_category3'
TBLPROPERTIES ('parquet.compression'='SNAPPY');

-- ============================================================
-- 手动修复分区（Spark Streaming 写入后需执行，或配置 MSCK REPAIR）
-- MSCK REPAIR TABLE hana_ods.ods_user;
-- MSCK REPAIR TABLE hana_ods.ods_order_info;
-- MSCK REPAIR TABLE hana_ods.ods_order_detail;
-- MSCK REPAIR TABLE hana_ods.ods_cart_info;
-- MSCK REPAIR TABLE hana_ods.ods_payment_info;
-- MSCK REPAIR TABLE hana_ods.ods_sku_info;
-- MSCK REPAIR TABLE hana_ods.ods_base_trademark;
-- MSCK REPAIR TABLE hana_ods.ods_base_category1;
-- MSCK REPAIR TABLE hana_ods.ods_base_category2;
-- MSCK REPAIR TABLE hana_ods.ods_base_category3;
-- ============================================================

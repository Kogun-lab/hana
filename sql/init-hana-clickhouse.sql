CREATE DATABASE IF NOT EXISTS hana;

CREATE TABLE IF NOT EXISTS hana.user_log
(
    `id` UInt64,
    `username` String,
    `nickname` String,
    `create_time` DateTime
)
ENGINE = MergeTree
ORDER BY (id, create_time);

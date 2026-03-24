package com.dataplatform.dataservice.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final JdbcTemplate clickHouseJdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "${topics.user}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message) {
        try {
            JsonNode root = objectMapper.readTree(message);
            String op = root.path("payload").path("op").asText();
            JsonNode after = root.path("payload").path("after");

            if (after.isNull() || after.isMissingNode()) {
                log.info("Skip delete event");
                return;
            }

            Long id = after.path("id").asLong();
            String username = after.path("username").asText();
            String nickname = after.path("nickname").asText();
            long createTimeMillis = after.path("create_time").asLong();
            Timestamp createTime = new Timestamp(createTimeMillis);

            log.info("Received event op={} user={}", op, username);

            if ("c".equals(op) || "r".equals(op)) {
                clickHouseJdbcTemplate.update(
                        "INSERT INTO user_log (id, username, nickname, create_time) VALUES (?, ?, ?, ?)",
                        id, username, nickname, createTime
                );
                log.info("Inserted user {} into ClickHouse", username);
            } else if ("u".equals(op)) {
                clickHouseJdbcTemplate.update(
                        "INSERT INTO user_log (id, username, nickname, create_time) VALUES (?, ?, ?, ?)",
                        id, username, nickname, createTime
                );
                log.info("Updated user {} in ClickHouse", username);
            }
        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
        }
    }
}

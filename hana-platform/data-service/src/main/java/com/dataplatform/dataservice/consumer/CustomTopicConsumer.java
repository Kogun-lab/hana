package com.dataplatform.dataservice.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CustomTopicConsumer {

    @KafkaListener(
            topics = "${topics.custom:demo.custom.topic}",
            groupId = "${spring.kafka.consumer.custom-group-id:${spring.kafka.consumer.group-id}}"
    )
    public void consume(ConsumerRecord<String, String> record) {
        log.info(
                "Received custom topic message, topic={}, partition={}, offset={}, key={}, value={}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key(),
                record.value()
        );
    }
}

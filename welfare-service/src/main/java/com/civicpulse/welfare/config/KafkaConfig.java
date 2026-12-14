package com.civicpulse.welfare.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    public static final String TOPIC_PAID = "welfare.disbursement.paid";
    @Bean
    NewTopic welfareDisbursementPaidTopic() {
        return TopicBuilder.name(TOPIC_PAID).partitions(3).replicas(1).build();
    }
}

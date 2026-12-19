package com.civicpulse.reporting.config;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
@Configuration
public class KafkaTopicConfig {
    @Bean
    NewTopic grievanceFiledTopic() { return topic("grievance-filed"); }
    @Bean
    NewTopic grievanceEscalatedTopic() { return topic("grievance-escalated"); }
    @Bean
    NewTopic grievanceResolvedTopic() { return topic("grievance-resolved"); }
    @Bean
    NewTopic applicationSubmittedTopic() { return topic("application-submitted"); }
    @Bean
    NewTopic certificateIssuedTopic() { return topic("certificate-issued"); }
    // This is the actual topic emitted by the existing Milestone 3 Welfare service.
    @Bean
    NewTopic welfarePaidTopic() { return topic("welfare.disbursement.paid"); }
    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }
}

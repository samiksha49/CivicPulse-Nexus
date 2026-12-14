package com.civicpulse.welfare.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class DisbursementEventPublisher {
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public void publishAfterCommit(DisbursementPaidEvent event) {
        Runnable send = () -> {
            String payload = json.writeValueAsString(event);
            kafka.send("welfare.disbursement.paid", event.department(), payload)
                .whenComplete((result, error) -> {
                    if (error != null) log.error("Kafka send failed for {}", event.reference(), error);
                    else log.info("Event sent {} to partition {}", event.reference(), result.getRecordMetadata().partition());
                });
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send.run(); }
            });
        } else {
            send.run();
        }
    }
}

package com.civicpulse.budget.event;

import com.civicpulse.budget.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component @RequiredArgsConstructor @Slf4j
public class DisbursementPaidConsumer {
    private final BudgetService budgetService;
    private final JsonMapper json;

    @KafkaListener(topics = "welfare.disbursement.paid", groupId = "budget-service")
    public void onPaid(String payload) {
        DisbursementPaidEvent event = json.readValue(payload, DisbursementPaidEvent.class);
        log.info("Received payment event {} for {}", event.reference(), event.department());
        budgetService.recordDisbursement(event.department(), event.fiscalYear(), event.amount(), event.reference(),
            "Welfare payout " + event.schemeCode() + " citizen " + event.citizenId());
    }
}

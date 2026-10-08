package com.manacommunity.notification.controller;

import com.manacommunity.notification.domain.entity.NotificationDeliveryLog;
import com.manacommunity.notification.domain.entity.NotificationDeliveryLog.DeliveryStatus;
import com.manacommunity.notification.domain.repository.NotificationDeliveryLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Tag(name = "Delivery Webhooks", description = "Callback Receiver for Provider Delivery Statuses")
@Slf4j
@RestController
@RequestMapping("/api/notifications/webhooks")
@RequiredArgsConstructor
public class DeliveryWebhookController {

    private final NotificationDeliveryLogRepository logRepo;

    public record WebhookStatusUpdate(
            String providerMessageId,
            String status, // DELIVERED, BOUNCED, FAILED
            String errorMessage
    ) {}

    @Operation(summary = "Ingest delivery status receipt from external messaging providers")
    @PostMapping("/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@RequestBody WebhookStatusUpdate update) {
        log.info("[Webhook Receiver] Received delivery status update for message '{}': {}",
                update.providerMessageId(), update.status());

        if (update.providerMessageId() == null || update.providerMessageId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "providerMessageId is required"));
        }

        Optional<NotificationDeliveryLog> logOpt = logRepo.findByProviderMessageId(update.providerMessageId());
        if (logOpt.isEmpty()) {
            log.warn("[Webhook Receiver] Delivery log not found for providerMessageId: {}", update.providerMessageId());
            return ResponseEntity.ok(Map.of("status", "NOT_FOUND_ACKNOWLEDGED"));
        }

        NotificationDeliveryLog deliveryLog = logOpt.get();
        try {
            DeliveryStatus newStatus = DeliveryStatus.valueOf(update.status().toUpperCase());
            deliveryLog.setStatus(newStatus);
            if (update.errorMessage() != null) {
                deliveryLog.setErrorMessage(update.errorMessage());
            }
            logRepo.save(deliveryLog);
            return ResponseEntity.ok(Map.of("status", "UPDATED", "newStatus", newStatus));
        } catch (IllegalArgumentException e) {
            log.error("Unknown status value in webhook: {}", update.status());
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status value: " + update.status()));
        }
    }
}

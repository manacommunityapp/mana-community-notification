package com.manacommunity.notification.controller;

import com.manacommunity.notification.domain.entity.DomainEventLog;
import com.manacommunity.notification.domain.entity.Notification.NotificationCategory;
import com.manacommunity.notification.domain.entity.Notification.NotificationType;
import com.manacommunity.notification.domain.repository.DomainEventLogRepository;
import com.manacommunity.notification.dto.DomainEventIngestRequest;
import com.manacommunity.notification.dto.SendNotificationRequest;
import com.manacommunity.notification.service.NotificationService;
import com.manacommunity.notification.service.SmsDispatcherService;
import com.manacommunity.notification.service.WhatsAppDispatcherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@Tag(name = "Domain Event Ingestion", description = "Centralized Event Intake from Business Services")
@Slf4j
@RestController
@RequestMapping("/api/notifications/events")
@RequiredArgsConstructor
public class DomainEventIngestionController {

    private final DomainEventLogRepository eventLogRepository;
    private final NotificationService notificationService;
    private final SmsDispatcherService smsDispatcher;
    private final WhatsAppDispatcherService whatsAppDispatcher;

    @Operation(summary = "Ingest domain event from business service with idempotency")
    @PostMapping
    public ResponseEntity<Map<String, String>> ingestEvent(@Valid @RequestBody DomainEventIngestRequest req) {
        // Idempotency check
        if (eventLogRepository.findByEventIdAndEventType(req.eventId(), req.eventType()).isPresent()) {
            log.warn("Duplicate domain event ignored: {} - {}", req.eventType(), req.eventId());
            return ResponseEntity.ok(Map.of("status", "DUPLICATE_IGNORED", "eventId", req.eventId()));
        }

        DomainEventLog logEntry = DomainEventLog.builder()
                .eventId(req.eventId())
                .eventType(req.eventType())
                .communityId(req.communityId())
                .targetUserId(req.targetUserId())
                .entityType(req.entityType())
                .entityId(req.entityId())
                .status("PROCESSED")
                .build();
        eventLogRepository.save(logEntry);

        // Dispatch in-app, push, and email via NotificationService
        if (req.targetUserId() != null) {
            Long refId = null;
            if (req.entityId() != null && req.entityId().matches("\\d+")) {
                refId = Long.parseLong(req.entityId());
            }
            SendNotificationRequest notifReq = new SendNotificationRequest(
                    req.communityId(),
                    Collections.singletonList(req.targetUserId()),
                    NotificationType.GENERAL,
                    NotificationCategory.COMMUNITY,
                    req.priority(),
                    req.title() != null ? req.title() : req.eventType(),
                    req.message(),
                    null,
                    req.actionUrl(),
                    req.entityType(),
                    refId,
                    null,
                    false,
                    true,
                    true
            );
            notificationService.dispatchNotification(notifReq);
        }

        log.info("Successfully processed domain event: {} (ID: {})", req.eventType(), req.eventId());
        return ResponseEntity.ok(Map.of("status", "INGESTED", "eventId", req.eventId()));
    }
}

package com.manacommunity.notification.controller;

import com.manacommunity.common.event.DomainEventMessage;
import com.manacommunity.notification.dto.DomainEventIngestRequest;
import com.manacommunity.notification.service.NotificationOrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Domain Event Ingestion", description = "Centralized Event Intake from Business Services")
@Slf4j
@RestController
@RequestMapping("/api/notifications/events")
@RequiredArgsConstructor
public class DomainEventIngestionController {

    private final NotificationOrchestratorService orchestratorService;

    @Operation(summary = "Ingest domain event from business service with idempotency and preference routing")
    @PostMapping
    public ResponseEntity<Map<String, Object>> ingestEvent(@Valid @RequestBody DomainEventIngestRequest req) {
        log.info("[Event Ingest API] Ingesting event: {} (EventId: {})", req.eventType(), req.eventId());
        Map<String, Object> result = orchestratorService.processDomainEvent(req);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Ingest standard DomainEventMessage envelope from mana-community-common")
    @PostMapping("/message")
    public ResponseEntity<Map<String, Object>> ingestMessage(@RequestBody DomainEventMessage msg) {
        log.info("[Event Ingest API] Ingesting common event message: {} (EventId: {})", msg.getEventType(), msg.getEventId());
        Map<String, Object> result = orchestratorService.processDomainEvent(msg);
        return ResponseEntity.ok(result);
    }
}

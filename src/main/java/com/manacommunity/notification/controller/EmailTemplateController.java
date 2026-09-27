package com.manacommunity.notification.controller;

import com.manacommunity.notification.domain.entity.NotificationTemplate;
import com.manacommunity.notification.domain.repository.NotificationTemplateRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Templates", description = "Admin Email & Message Template Management")
@RestController
@RequestMapping("/api/notifications/templates")
@RequiredArgsConstructor
public class EmailTemplateController {

    private final NotificationTemplateRepository repo;

    @Operation(summary = "List all custom templates for community")
    @GetMapping
    public ResponseEntity<List<NotificationTemplate>> list(@RequestParam Long communityId) {
        return ResponseEntity.ok(repo.findByCommunityIdOrderByCodeAsc(communityId));
    }

    @Operation(summary = "Get custom template by code")
    @GetMapping("/{code}")
    public ResponseEntity<NotificationTemplate> getByCode(
            @RequestParam Long communityId, @PathVariable String code) {

        return repo.findByCommunityIdAndCode(communityId, code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create or update custom template")
    @PostMapping
    public ResponseEntity<NotificationTemplate> save(@RequestBody NotificationTemplate tpl) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(tpl));
    }

    @Operation(summary = "Delete custom template")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

// AdminController.java
package com.alerting.platform.controller;

import com.alerting.platform.dto.AlertDto;
import com.alerting.platform.service.AlertService;
import com.alerting.platform.service.ScheduledReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin operations for alert management")
public class AdminController {

    private final AlertService alertService;
    private final ScheduledReminderService scheduledReminderService;

    @PostMapping("/alerts")
    @Operation(summary = "Create a new alert")
    public ResponseEntity<AlertDto.Response> createAlert(
            @Valid @RequestBody AlertDto.CreateRequest request,
            @RequestHeader("User-Id") Long userId) {

        AlertDto.Response response = alertService.createAlert(request, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/alerts/{alertId}")
    @Operation(summary = "Update an existing alert")
    public ResponseEntity<AlertDto.Response> updateAlert(
            @PathVariable Long alertId,
            @Valid @RequestBody AlertDto.UpdateRequest request) {

        AlertDto.Response response = alertService.updateAlert(alertId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get all alerts with optional filters")
    public ResponseEntity<List<AlertDto.Response>> getAllAlerts(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String visibilityType) {

        AlertDto.FilterRequest filter = new AlertDto.FilterRequest();
        // Set filter parameters if provided

        List<AlertDto.Response> alerts = alertService.getAllAlerts(filter);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/alerts/{alertId}")
    @Operation(summary = "Get alert by ID")
    public ResponseEntity<AlertDto.Response> getAlertById(@PathVariable Long alertId) {
        AlertDto.Response alert = alertService.getAlertById(alertId);
        return ResponseEntity.ok(alert);
    }

    @DeleteMapping("/alerts/{alertId}")
    @Operation(summary = "Archive an alert")
    public ResponseEntity<Void> archiveAlert(@PathVariable Long alertId) {
        alertService.archiveAlert(alertId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reminders/trigger")
    @Operation(summary = "Manually trigger reminder notifications")
    public ResponseEntity<String> triggerReminders() {
        scheduledReminderService.triggerRemindersManually();
        return ResponseEntity.ok("Reminders triggered successfully");
    }

    @PostMapping("/snoozes/process")
    @Operation(summary = "Manually process expired snoozes")
    public ResponseEntity<String> processExpiredSnoozes() {
        scheduledReminderService.triggerExpiredSnoozesManually();
        return ResponseEntity.ok("Expired snoozes processed successfully");
    }
}


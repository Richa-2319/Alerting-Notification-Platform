// UserController.java
package com.alerting.platform.controller;

import com.alerting.platform.dto.UserDto;
import com.alerting.platform.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "User", description = "User operations for alert management")
public class UserController {

    private final UserService userService;

    @GetMapping("/alerts/active")
    @Operation(summary = "Get active alerts for the current user")
    public ResponseEntity<List<UserDto.ActiveAlertsResponse>> getActiveAlerts(
            @RequestHeader("User-Id") Long userId) {

        List<UserDto.ActiveAlertsResponse> alerts = userService.getActiveAlertsForUser(userId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/alerts/preferences")
    @Operation(summary = "Get user's alert preferences")
    public ResponseEntity<List<UserDto.AlertPreferenceResponse>> getAlertPreferences(
            @RequestHeader("User-Id") Long userId) {

        List<UserDto.AlertPreferenceResponse> preferences = userService.getUserAlertPreferences(userId);
        return ResponseEntity.ok(preferences);
    }

    @GetMapping("/alerts/snoozed")
    @Operation(summary = "Get snoozed alerts for the current user")
    public ResponseEntity<List<UserDto.AlertPreferenceResponse>> getSnoozedAlerts(
            @RequestHeader("User-Id") Long userId) {

        List<UserDto.AlertPreferenceResponse> snoozedAlerts = userService.getSnoozedAlertsForUser(userId);
        return ResponseEntity.ok(snoozedAlerts);
    }

    @PutMapping("/alerts/{alertId}/read")
    @Operation(summary = "Mark an alert as read")
    public ResponseEntity<String> markAlertAsRead(
            @PathVariable Long alertId,
            @RequestHeader("User-Id") Long userId) {

        userService.markAlertAsRead(userId, alertId);
        return ResponseEntity.ok("Alert marked as read");
    }

    @PutMapping("/alerts/{alertId}/unread")
    @Operation(summary = "Mark an alert as unread")
    public ResponseEntity<String> markAlertAsUnread(
            @PathVariable Long alertId,
            @RequestHeader("User-Id") Long userId) {

        userService.markAlertAsUnread(userId, alertId);
        return ResponseEntity.ok("Alert marked as unread");
    }

    @PutMapping("/alerts/{alertId}/snooze")
    @Operation(summary = "Snooze an alert for the day")
    public ResponseEntity<String> snoozeAlert(
            @PathVariable Long alertId,
            @RequestHeader("User-Id") Long userId) {

        userService.snoozeAlert(userId, alertId);
        return ResponseEntity.ok("Alert snoozed for the day");
    }
}
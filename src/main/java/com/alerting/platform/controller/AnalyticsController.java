// AnalyticsController.java
package com.alerting.platform.controller;

import com.alerting.platform.dto.AnalyticsDto;
import com.alerting.platform.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Analytics and metrics operations")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/system")
    @Operation(summary = "Get system-wide analytics metrics")
    public ResponseEntity<AnalyticsDto.SystemMetrics> getSystemMetrics() {
        AnalyticsDto.SystemMetrics metrics = analyticsService.getSystemMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/alerts/{alertId}")
    @Operation(summary = "Get analytics metrics for a specific alert")
    public ResponseEntity<AnalyticsDto.AlertMetrics> getAlertMetrics(@PathVariable Long alertId) {
        AnalyticsDto.AlertMetrics metrics = analyticsService.getAlertMetrics(alertId);
        return ResponseEntity.ok(metrics);
    }
}
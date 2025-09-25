// AlertDto.java
package com.alerting.platform.dto;

import com.alerting.platform.enums.AlertStatus;
import com.alerting.platform.enums.DeliveryType;
import com.alerting.platform.enums.Severity;
import com.alerting.platform.enums.VisibilityType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class AlertDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Message is required")
        private String message;

        @NotNull(message = "Severity is required")
        private Severity severity;

        @NotNull(message = "Delivery type is required")
        private DeliveryType deliveryType;

        @NotNull(message = "Visibility type is required")
        private VisibilityType visibilityType;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime expiryTime;

        private Integer reminderFrequencyHours = 2;

        private Boolean remindersEnabled = true;

        // Target audiences based on visibility type
        private List<Long> targetTeamIds;
        private List<Long> targetUserIds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String message;
        private Severity severity;
        private AlertStatus status;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime expiryTime;

        private Boolean remindersEnabled;

        private List<Long> targetTeamIds;
        private List<Long> targetUserIds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private String message;
        private Severity severity;
        private DeliveryType deliveryType;
        private VisibilityType visibilityType;
        private AlertStatus status;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime expiryTime;

        private int reminderFrequencyHours;
        private boolean remindersEnabled;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;

        private String createdBy;
        private List<String> targetTeams;
        private List<String> targetUsers;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FilterRequest {
        private Severity severity;
        private AlertStatus status;
        private VisibilityType visibilityType;
        private Long createdBy;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAfter;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdBefore;
    }
}


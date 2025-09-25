// AlertService.java
package com.alerting.platform.service;

import com.alerting.platform.dto.AlertDto;
import com.alerting.platform.entity.Alert;
import com.alerting.platform.entity.Team;
import com.alerting.platform.entity.User;
import com.alerting.platform.enums.AlertStatus;
import com.alerting.platform.enums.VisibilityType;
import com.alerting.platform.observer.AlertSubject;
import com.alerting.platform.observer.AlertObserver;
import com.alerting.platform.repository.AlertRepository;
import com.alerting.platform.repository.TeamRepository;
import com.alerting.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService implements AlertSubject {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final List<AlertObserver> observers = new ArrayList<>();

    @Override
    public void addObserver(AlertObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(AlertObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Alert alert, String eventType) {
        for (AlertObserver observer : observers) {
            observer.update(alert, eventType);
        }
    }

    @Transactional
    public AlertDto.Response createAlert(AlertDto.CreateRequest request, Long createdById) {
        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Alert alert = new Alert();
        alert.setTitle(request.getTitle());
        alert.setMessage(request.getMessage());
        alert.setSeverity(request.getSeverity());
        alert.setDeliveryType(request.getDeliveryType());
        alert.setVisibilityType(request.getVisibilityType());
        alert.setStartTime(request.getStartTime() != null ? request.getStartTime() : LocalDateTime.now());
        alert.setExpiryTime(request.getExpiryTime());
        alert.setReminderFrequencyHours(request.getReminderFrequencyHours());
        alert.setRemindersEnabled(request.getRemindersEnabled());
        alert.setCreatedBy(createdBy);
        alert.setStatus(AlertStatus.ACTIVE);

        // Set target audiences based on visibility type
        if (request.getVisibilityType() == VisibilityType.TEAM && request.getTargetTeamIds() != null) {
            Set<Team> targetTeams = new HashSet<>(teamRepository.findAllById(request.getTargetTeamIds()));
            alert.setTargetTeams(targetTeams);
        }

        if (request.getVisibilityType() == VisibilityType.USER && request.getTargetUserIds() != null) {
            Set<User> targetUsers = new HashSet<>(userRepository.findAllById(request.getTargetUserIds()));
            alert.setTargetUsers(targetUsers);
        }

        Alert savedAlert = alertRepository.save(alert);
        log.info("Created alert: {} by user: {}", savedAlert.getTitle(), createdBy.getUsername());

        // Notify observers about new alert
        notifyObservers(savedAlert, "CREATED");

        return convertToResponse(savedAlert);
    }

    @Transactional
    public AlertDto.Response updateAlert(Long alertId, AlertDto.UpdateRequest request) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        if (request.getTitle() != null) {
            alert.setTitle(request.getTitle());
        }
        if (request.getMessage() != null) {
            alert.setMessage(request.getMessage());
        }
        if (request.getSeverity() != null) {
            alert.setSeverity(request.getSeverity());
        }
        if (request.getStatus() != null) {
            alert.setStatus(request.getStatus());
        }
        if (request.getExpiryTime() != null) {
            alert.setExpiryTime(request.getExpiryTime());
        }
        if (request.getRemindersEnabled() != null) {
            alert.setRemindersEnabled(request.getRemindersEnabled());
        }

        // Update target audiences
        if (request.getTargetTeamIds() != null) {
            Set<Team> targetTeams = new HashSet<>(teamRepository.findAllById(request.getTargetTeamIds()));
            alert.setTargetTeams(targetTeams);
        }

        if (request.getTargetUserIds() != null) {
            Set<User> targetUsers = new HashSet<>(userRepository.findAllById(request.getTargetUserIds()));
            alert.setTargetUsers(targetUsers);
        }

        Alert updatedAlert = alertRepository.save(alert);
        log.info("Updated alert: {}", updatedAlert.getTitle());

        // Notify observers about alert update
        notifyObservers(updatedAlert, "UPDATED");

        return convertToResponse(updatedAlert);
    }

    public List<AlertDto.Response> getAllAlerts(AlertDto.FilterRequest filter) {
        List<Alert> alerts;

        if (filter == null) {
            alerts = alertRepository.findAll();
        } else {
            // Apply filters (simplified implementation)
            if (filter.getStatus() != null) {
                alerts = alertRepository.findByStatus(filter.getStatus());
            } else if (filter.getSeverity() != null) {
                alerts = alertRepository.findBySeverity(filter.getSeverity());
            } else {
                alerts = alertRepository.findAll();
            }
        }

        return alerts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public AlertDto.Response getAlertById(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        return convertToResponse(alert);
    }

    @Transactional
    public void archiveAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        alert.setStatus(AlertStatus.ARCHIVED);
        alertRepository.save(alert);
        log.info("Archived alert: {}", alert.getTitle());
    }

    public List<Alert> getActiveAlerts() {
        return alertRepository.findActiveAlerts(AlertStatus.ACTIVE, LocalDateTime.now());
    }

    public List<Alert> getAlertsForReminders() {
        return alertRepository.findAlertsForReminders(LocalDateTime.now());
    }

    private AlertDto.Response convertToResponse(Alert alert) {
        AlertDto.Response response = new AlertDto.Response();
        response.setId(alert.getId());
        response.setTitle(alert.getTitle());
        response.setMessage(alert.getMessage());
        response.setSeverity(alert.getSeverity());
        response.setDeliveryType(alert.getDeliveryType());
        response.setVisibilityType(alert.getVisibilityType());
        response.setStatus(alert.getStatus());
        response.setStartTime(alert.getStartTime());
        response.setExpiryTime(alert.getExpiryTime());
        response.setReminderFrequencyHours(alert.getReminderFrequencyHours());
        response.setRemindersEnabled(alert.getRemindersEnabled());
        response.setCreatedAt(alert.getCreatedAt());
        response.setUpdatedAt(alert.getUpdatedAt());

        if (alert.getCreatedBy() != null) {
            response.setCreatedBy(alert.getCreatedBy().getUsername());
        }

        if (alert.getTargetTeams() != null && !alert.getTargetTeams().isEmpty()) {
            response.setTargetTeams(alert.getTargetTeams().stream()
                    .map(Team::getName)
                    .collect(Collectors.toList()));
        }

        if (alert.getTargetUsers() != null && !alert.getTargetUsers().isEmpty()) {
            response.setTargetUsers(alert.getTargetUsers().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toList()));
        }

        return response;
    }
}
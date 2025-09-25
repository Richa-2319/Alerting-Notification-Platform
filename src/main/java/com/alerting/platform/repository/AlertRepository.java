// AlertRepository.java
package com.alerting.platform.repository;

import com.alerting.platform.entity.Alert;
import com.alerting.platform.enums.AlertStatus;
import com.alerting.platform.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByStatus(AlertStatus status);

    List<Alert> findBySeverity(Severity severity);

    List<Alert> findByStatusAndSeverity(AlertStatus status, Severity severity);

    @Query("SELECT a FROM Alert a WHERE a.status = :status AND a.expiryTime > :now")
    List<Alert> findActiveAlerts(@Param("status") AlertStatus status, @Param("now") LocalDateTime now);

    @Query("SELECT a FROM Alert a WHERE a.remindersEnabled = true AND a.status = 'ACTIVE' " +
            "AND (a.expiryTime IS NULL OR a.expiryTime > :now)")
    List<Alert> findAlertsForReminders(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM Alert a WHERE a.createdBy.id = :userId")
    List<Alert> findByCreatedByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Alert a WHERE a.severity = :severity")
    Long countBySeverity(@Param("severity") Severity severity);
}
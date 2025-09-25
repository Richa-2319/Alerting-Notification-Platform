// UserAlertPreferenceRepository.java
package com.alerting.platform.repository;

import com.alerting.platform.entity.UserAlertPreference;
import com.alerting.platform.enums.PreferenceState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserAlertPreferenceRepository extends JpaRepository<UserAlertPreference, Long> {

    Optional<UserAlertPreference> findByUserIdAndAlertId(Long userId, Long alertId);

    List<UserAlertPreference> findByUserId(Long userId);

    List<UserAlertPreference> findByAlertId(Long alertId);

    List<UserAlertPreference> findByState(PreferenceState state);

    @Query("SELECT uap FROM UserAlertPreference uap WHERE uap.user.id = :userId AND uap.state = :state")
    List<UserAlertPreference> findByUserIdAndState(@Param("userId") Long userId, @Param("state") PreferenceState state);

    @Query("SELECT COUNT(uap) FROM UserAlertPreference uap WHERE uap.alert.id = :alertId AND uap.state = :state")
    Long countByAlertIdAndState(@Param("alertId") Long alertId, @Param("state") PreferenceState state);

    @Query("SELECT uap FROM UserAlertPreference uap WHERE uap.state = 'SNOOZED' AND uap.snoozedUntil < :now")
    List<UserAlertPreference> findExpiredSnoozes(@Param("now") LocalDateTime now);

    @Query("SELECT uap FROM UserAlertPreference uap WHERE uap.state = 'UNREAD' " +
            "AND (uap.lastReminderSent IS NULL OR uap.lastReminderSent < :cutoff) " +
            "AND uap.alert.remindersEnabled = true")
    List<UserAlertPreference> findUsersNeedingReminders(@Param("cutoff") LocalDateTime cutoff);
}
package com.example.prabhim.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.MembershipEmailReminder;
import com.example.prabhim.entity.enums.ReminderStatus;
import com.example.prabhim.entity.enums.ReminderType;

@Repository
public interface MembershipEmailReminderRepository extends JpaRepository<MembershipEmailReminder, UUID> {

    boolean existsByOrganizationIdAndMembershipIdAndExpiryDateAndReminderType(
            UUID organizationId,
            UUID membershipId,
            LocalDate expiryDate,
            ReminderType reminderType
    );

    Optional<MembershipEmailReminder> findByOrganizationIdAndMembershipIdAndExpiryDateAndReminderType(
            UUID organizationId,
            UUID membershipId,
            LocalDate expiryDate,
            ReminderType reminderType
    );

    List<MembershipEmailReminder> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<MembershipEmailReminder> findByMembershipIdOrderByCreatedAtDesc(UUID membershipId);

    @Query("""
            SELECT r FROM MembershipEmailReminder r
            WHERE r.status = com.example.prabhim.entity.enums.ReminderStatus.PENDING
               OR (r.status = com.example.prabhim.entity.enums.ReminderStatus.FAILED
                   AND r.attempts < :maxAttempts
                   AND (r.nextRetryAt IS NULL OR r.nextRetryAt <= :now))
               OR (r.status = com.example.prabhim.entity.enums.ReminderStatus.PROCESSING
                   AND r.updatedAt < :staleBefore)
            ORDER BY r.createdAt ASC
            """)
    List<MembershipEmailReminder> findActionableReminders(
            @Param("maxAttempts") int maxAttempts,
            @Param("now") LocalDateTime now,
            @Param("staleBefore") LocalDateTime staleBefore
    );

    /**
     * Atomically claims a reminder for exclusive processing by a single scheduler run / app instance.
     * Returns 1 if claimed by this caller, or 0 if already claimed or ineligible.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE MembershipEmailReminder r
            SET r.status = com.example.prabhim.entity.enums.ReminderStatus.PROCESSING,
                r.attempts = r.attempts + 1,
                r.updatedAt = :now
            WHERE r.id = :id
              AND (
                r.status = com.example.prabhim.entity.enums.ReminderStatus.PENDING
                OR (r.status = com.example.prabhim.entity.enums.ReminderStatus.FAILED
                    AND r.attempts < :maxAttempts
                    AND (r.nextRetryAt IS NULL OR r.nextRetryAt <= :now))
                OR (r.status = com.example.prabhim.entity.enums.ReminderStatus.PROCESSING
                    AND r.updatedAt < :staleBefore)
              )
            """)
    int claimForProcessing(
            @Param("id") UUID id,
            @Param("maxAttempts") int maxAttempts,
            @Param("now") LocalDateTime now,
            @Param("staleBefore") LocalDateTime staleBefore
    );

    /**
     * Marks a reminder as SKIPPED when membership is cancelled/deleted/renewed.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE MembershipEmailReminder r
            SET r.status = com.example.prabhim.entity.enums.ReminderStatus.SKIPPED,
                r.lastError = :reason,
                r.nextRetryAt = NULL,
                r.updatedAt = :now
            WHERE r.membershipId = :membershipId
              AND r.status IN (
                  com.example.prabhim.entity.enums.ReminderStatus.PENDING,
                  com.example.prabhim.entity.enums.ReminderStatus.FAILED
              )
            """)
    int skipPendingByMembershipId(
            @Param("membershipId") UUID membershipId,
            @Param("reason") String reason,
            @Param("now") LocalDateTime now
    );

    List<MembershipEmailReminder> findByStatus(ReminderStatus status);
}

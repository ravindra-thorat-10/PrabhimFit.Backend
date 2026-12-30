package com.example.prabhim.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.Membership;
import com.example.prabhim.entity.enums.MembershipStatus;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    List<Membership> findByMemberIdOrderByCreatedAtDesc(UUID memberId);

    Optional<Membership> findFirstByMemberIdAndStatusOrderByEndDateDesc(UUID memberId, MembershipStatus status);

    @Query("SELECT m FROM Membership m WHERE m.member.id = :memberId ORDER BY m.endDate DESC LIMIT 1")
    Optional<Membership> findLatestMembershipByMemberId(@Param("memberId") UUID memberId);

    long countByStatus(MembershipStatus status);

    @Query("SELECT COUNT(m) FROM Membership m WHERE m.member.user.id = :userId AND m.status = :status")
    long countByMemberUserIdAndStatus(@Param("userId") UUID userId, @Param("status") MembershipStatus status);

    @Query("SELECT COUNT(m) FROM Membership m WHERE LOWER(m.planName) = LOWER(:planName) AND m.status = :status")
    long countByPlanNameIgnoreCaseAndStatus(@Param("planName") String planName, @Param("status") MembershipStatus status);

    @Query("SELECT COUNT(m) FROM Membership m WHERE m.member.user.id = :userId AND LOWER(m.planName) = LOWER(:planName) AND m.status = :status")
    long countByMemberUserIdAndPlanNameIgnoreCaseAndStatus(@Param("userId") UUID userId, @Param("planName") String planName, @Param("status") MembershipStatus status);

    @Query("SELECT COUNT(m) FROM Membership m WHERE m.status = 'ACTIVE' AND m.endDate BETWEEN :startDate AND :endDate")
    long countExpiringBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(m) FROM Membership m WHERE m.member.user.id = :userId AND m.status = 'ACTIVE' AND m.endDate BETWEEN :startDate AND :endDate")
    long countExpiringBetweenByUserId(@Param("userId") UUID userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<Membership> findByStatus(MembershipStatus status);

    List<Membership> findByStatusOrderByEndDateAsc(MembershipStatus status);

    List<Membership> findByEndDateBetweenOrderByEndDateAsc(LocalDate startDate, LocalDate endDate);

    @Query("""
            SELECT m FROM Membership m
            JOIN FETCH m.member mem
            JOIN FETCH mem.user u
            WHERE m.status = com.example.prabhim.entity.enums.MembershipStatus.ACTIVE
              AND m.endDate = :endDate
            ORDER BY u.id ASC, m.id ASC
            """)
    List<Membership> findActiveByEndDateWithMemberAndOwner(@Param("endDate") LocalDate endDate);

    @Query("""
            SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
            FROM Membership m
            WHERE m.member.id = :memberId
              AND m.id <> :currentMembershipId
              AND m.status = com.example.prabhim.entity.enums.MembershipStatus.ACTIVE
              AND m.endDate > :endDate
            """)
    boolean existsActiveRenewedMembershipAfter(
            @Param("memberId") UUID memberId,
            @Param("currentMembershipId") UUID currentMembershipId,
            @Param("endDate") LocalDate endDate
    );

    void deleteByMemberId(UUID memberId);
}

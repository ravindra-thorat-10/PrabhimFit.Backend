package com.example.prabhim.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.Attendance;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID>, JpaSpecificationExecutor<Attendance> {

    List<Attendance> findByMemberIdOrderByCheckInTimeDesc(UUID memberId);

    List<Attendance> findTop10ByMemberIdOrderByCheckInTimeDesc(UUID memberId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.member.id = :memberId")
    long countTotalVisitsByMemberId(@Param("memberId") UUID memberId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.member.id = :memberId AND a.checkInTime >= :startOfMonth")
    long countVisitsThisMonthByMemberId(@Param("memberId") UUID memberId,
            @Param("startOfMonth") LocalDateTime startOfMonth);

    @Query("SELECT a FROM Attendance a WHERE a.member.id = :memberId ORDER BY a.checkInTime DESC LIMIT 1")
    Optional<Attendance> findLatestByMemberId(@Param("memberId") UUID memberId);

    Optional<Attendance> findByClientId(UUID clientId);

    Optional<Attendance> findFirstByClientIdAndUserId(UUID clientId, UUID userId);

    List<Attendance> findByTrainerId(UUID trainerId);

    long countByUserId(UUID userId);

    @Query("SELECT a FROM Attendance a " +
            "LEFT JOIN a.member m " +
            "LEFT JOIN a.trainer t WHERE " +
            "a.user.id = :userId AND " +
            "a.checkInTime BETWEEN :startOfDay AND :endOfDay AND " +
            "(:search IS NULL OR :search = '' OR " +
            "(m IS NOT NULL AND (" +
            "LOWER(CONCAT(COALESCE(m.firstName, ''), ' ', COALESCE(m.lastName, ''))) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(m.memberCode, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "COALESCE(m.phone, '') LIKE CONCAT('%', :search, '%'))) OR " +
            "(t IS NOT NULL AND (" +
            "LOWER(COALESCE(t.fullName, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(t.trainerCode, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "COALESCE(t.phone, '') LIKE CONCAT('%', :search, '%')))) AND " +
            "(:status IS NULL OR :status = '' OR UPPER(:status) = 'ALL' OR UPPER(a.status) = UPPER(:status)) " +
            "ORDER BY a.checkInTime DESC")
    Page<Attendance> findByFiltersAndUserId(
            @Param("userId") UUID userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("search") String search,
            @Param("status") String status,
            Pageable pageable
    );

    @Query("SELECT a FROM Attendance a WHERE " +
            "a.user.id = :userId AND " +
            "a.checkInTime BETWEEN :startOfDay AND :endOfDay " +
            "ORDER BY a.checkInTime DESC")
    List<Attendance> findAllForExportByUserId(
            @Param("userId") UUID userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    List<Attendance> findByUserIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(UUID userId, LocalDateTime start, LocalDateTime end);

    List<Attendance> findByUserIdAndIsTrainerAttendanceTrueAndCheckInTimeBetweenOrderByCheckInTimeDesc(
            UUID userId, LocalDateTime start, LocalDateTime end);

    List<Attendance> findByUserIdAndTrainerIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
            UUID userId, UUID trainerId, LocalDateTime start, LocalDateTime end);

    List<Attendance> findByCheckInTimeBetweenOrderByCheckInTimeDesc(LocalDateTime start, LocalDateTime end);

    long countByCheckInTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.user.id = :userId AND a.checkInTime BETWEEN :startOfDay AND :endOfDay AND UPPER(a.status) = 'PRESENT'")
    long countOnTimeCheckInsBetweenByUserId(@Param("userId") UUID userId, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.user.id = :userId AND a.checkInTime BETWEEN :startOfDay AND :endOfDay AND UPPER(a.status) = 'LATE'")
    long countLateArrivalsBetweenByUserId(@Param("userId") UUID userId, @Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInTime BETWEEN :startOfDay AND :endOfDay AND UPPER(a.status) = 'PRESENT'")
    long countOnTimeCheckInsBetween(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInTime BETWEEN :startOfDay AND :endOfDay AND UPPER(a.status) = 'LATE'")
    long countLateArrivalsBetween(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInTime BETWEEN :startOfDay AND :endOfDay")
    long countTotalCheckInsBetween(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    void deleteByMemberId(UUID memberId);
}

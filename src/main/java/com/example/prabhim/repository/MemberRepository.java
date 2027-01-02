package com.example.prabhim.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.enums.MemberStatus;

@Repository
public interface MemberRepository extends JpaRepository<Member, UUID>, JpaSpecificationExecutor<Member> {

    Optional<Member> findByMemberCode(String memberCode);

    Optional<Member> findByEmail(String email);

    Optional<Member> findFirstByUserIdAndMemberCodeIgnoreCase(UUID userId, String memberCode);

    Optional<Member> findFirstByUserIdAndEmailIgnoreCase(UUID userId, String email);

    List<Member> findByUserId(UUID userId);

    boolean existsByEmail(String email);

    boolean existsByUserIdAndEmailIgnoreCase(UUID userId, String email);

    boolean existsByMemberCode(String memberCode);

    boolean existsByUserIdAndMemberCodeIgnoreCase(UUID userId, String memberCode);

    @Query("SELECT m.memberCode FROM Member m WHERE m.memberCode LIKE 'PF-%' OR m.memberCode LIKE '#PF-%' OR m.memberCode LIKE 'FC-%' OR m.memberCode LIKE 'GM-%' OR m.memberCode LIKE '#GM-%' ORDER BY m.createdAt DESC LIMIT 1")
    Optional<String> findLatestMemberCode();

    long count();

    long countByUserId(UUID userId);

    long countByStatus(MemberStatus status);

    long countByUserIdAndStatus(UUID userId, MemberStatus status);

    long countByJoinDateBetween(LocalDate startDate, LocalDate endDate);

    long countByCreatedAtBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);

    List<Member> findByAssignedTrainerId(UUID trainerId);

    @Query("SELECT COUNT(m) FROM Member m LEFT JOIN m.assignedTrainer at LEFT JOIN m.trainer ut WHERE at.id = :trainerId OR ut.id = :trainerId")
    long countByTrainerId(@Param("trainerId") UUID trainerId);

    @Query("SELECT COUNT(m) FROM Member m LEFT JOIN m.assignedTrainer at LEFT JOIN m.trainer ut WHERE m.user.id = :userId AND (at.id = :trainerId OR ut.id = :trainerId)")
    long countByUserIdAndTrainerId(@Param("userId") UUID userId, @Param("trainerId") UUID trainerId);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.user.id = :userId AND (m.assignedTrainer IS NOT NULL OR m.trainer IS NOT NULL)")
    long countByUserIdAndTrainerIsNotNull(@Param("userId") UUID userId);
}

package com.example.prabhim.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.WorkoutRoutine;

@Repository
public interface WorkoutRoutineRepository extends JpaRepository<WorkoutRoutine, UUID>, JpaSpecificationExecutor<WorkoutRoutine> {

    List<WorkoutRoutine> findByMemberIdOrderByCreatedAtDesc(UUID memberId);

    List<WorkoutRoutine> findByTrainerIdOrderByCreatedAtDesc(UUID trainerId);

    List<WorkoutRoutine> findByStatusIgnoreCase(String status);

    long countByStatusIgnoreCase(String status);

    @Query("SELECT COUNT(w) FROM WorkoutRoutine w WHERE w.user.id = :userId OR (w.user IS NULL AND (LOWER(COALESCE(w.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(w.creatorEmail, '')) IN (:email, :userIdStr)))")
    long countOwnedBy(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr);

    @Query("SELECT COUNT(w) FROM WorkoutRoutine w WHERE UPPER(w.status) = UPPER(:status) AND (w.user.id = :userId OR (w.user IS NULL AND (LOWER(COALESCE(w.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(w.creatorEmail, '')) IN (:email, :userIdStr))))")
    long countOwnedByStatus(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr, @Param("status") String status);

    Optional<WorkoutRoutine> findFirstByMemberIdAndStatusIgnoreCaseOrderByCreatedAtDesc(UUID memberId, String status);
}


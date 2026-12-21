package com.example.prabhim.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.DietPlan;

@Repository
public interface DietPlanRepository extends JpaRepository<DietPlan, UUID>, JpaSpecificationExecutor<DietPlan> {

    List<DietPlan> findByMemberIdOrderByCreatedAtDesc(UUID memberId);

    Optional<DietPlan> findFirstByMemberIdAndStatusOrderByCreatedAtDesc(UUID memberId, String status);

    List<DietPlan> findByTrainerIdOrderByCreatedAtDesc(UUID trainerId);

    List<DietPlan> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);

    long countByStatusIgnoreCase(String status);

    @Query("SELECT COUNT(d) FROM DietPlan d WHERE d.user.id = :userId OR (d.user IS NULL AND (LOWER(COALESCE(d.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(d.creatorEmail, '')) IN (:email, :userIdStr)))")
    long countOwnedBy(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr);

    @Query("SELECT COUNT(d) FROM DietPlan d WHERE UPPER(d.status) = UPPER(:status) AND (d.user.id = :userId OR (d.user IS NULL AND (LOWER(COALESCE(d.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(d.creatorEmail, '')) IN (:email, :userIdStr))))")
    long countOwnedByStatus(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr, @Param("status") String status);

    @Query("SELECT AVG(d.dailyCalories) FROM DietPlan d WHERE d.dailyCalories IS NOT NULL AND (d.user.id = :userId OR (d.user IS NULL AND (LOWER(COALESCE(d.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(d.creatorEmail, '')) IN (:email, :userIdStr))))")
    Double findAverageCaloriesOwnedBy(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr);

    @Query("SELECT AVG(d.dailyWaterTarget) FROM DietPlan d WHERE d.dailyWaterTarget IS NOT NULL AND (d.user.id = :userId OR (d.user IS NULL AND (LOWER(COALESCE(d.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(d.creatorEmail, '')) IN (:email, :userIdStr))))")
    Double findAverageWaterTargetOwnedBy(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr);

    @Query("SELECT AVG(d.dailyCalories) FROM DietPlan d WHERE d.dailyCalories IS NOT NULL")
    Double findAverageCalories();

    @Query("SELECT AVG(d.dailyWaterTarget) FROM DietPlan d WHERE d.dailyWaterTarget IS NOT NULL")
    Double findAverageWaterTarget();

    void deleteByMemberId(UUID memberId);
}


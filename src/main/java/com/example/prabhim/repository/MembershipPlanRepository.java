package com.example.prabhim.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.MembershipPlan;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, UUID> {

    Optional<MembershipPlan> findByName(String name);

    Optional<MembershipPlan> findByNameIgnoreCase(String name);

    Optional<MembershipPlan> findFirstByUserIdAndNameIgnoreCase(UUID userId, String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByUserIdAndNameIgnoreCase(UUID userId, String name);

    long countByUserId(UUID userId);

    List<MembershipPlan> findAllByOrderByPriceAsc();

    List<MembershipPlan> findByUserIdOrderByPriceAsc(UUID userId);

    List<MembershipPlan> findByStatusOrderByPriceAsc(String status);

    List<MembershipPlan> findByUserIdAndStatusIgnoreCaseOrderByPriceAsc(UUID userId, String status);

    @Query("SELECT p FROM MembershipPlan p WHERE " +
            "p.user.id = :userId AND " +
            "(:planType IS NULL OR :planType = '' OR UPPER(:planType) = 'ALL' OR UPPER(COALESCE(p.planType, 'MEMBERSHIP')) = UPPER(:planType)) AND " +
            "(:status IS NULL OR :status = '' OR UPPER(:status) = 'ALL' OR UPPER(p.status) = UPPER(:status)) AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(p.features, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY p.price ASC")
    List<MembershipPlan> searchPlansByUserId(
            @Param("userId") UUID userId,
            @Param("planType") String planType,
            @Param("status") String status,
            @Param("search") String search
    );

    @Query("SELECT COUNT(p) FROM MembershipPlan p WHERE p.user.id = :userId AND UPPER(COALESCE(p.planType, 'MEMBERSHIP')) = UPPER(:planType)")
    long countByUserIdAndPlanType(@Param("userId") UUID userId, @Param("planType") String planType);

    long countByUserIdAndStatusIgnoreCase(UUID userId, String status);
}

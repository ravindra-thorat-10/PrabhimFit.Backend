package com.example.prabhim.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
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
}

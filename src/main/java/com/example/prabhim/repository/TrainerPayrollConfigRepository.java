package com.example.prabhim.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.TrainerPayrollConfig;

@Repository
public interface TrainerPayrollConfigRepository extends JpaRepository<TrainerPayrollConfig, UUID> {

    Optional<TrainerPayrollConfig> findByUserIdAndTrainerId(UUID userId, UUID trainerId);

    List<TrainerPayrollConfig> findByUserId(UUID userId);

    void deleteByTrainerId(UUID trainerId);
}

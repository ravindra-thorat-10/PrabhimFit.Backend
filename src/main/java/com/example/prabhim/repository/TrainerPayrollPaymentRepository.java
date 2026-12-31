package com.example.prabhim.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.TrainerPayrollPayment;

@Repository
public interface TrainerPayrollPaymentRepository extends JpaRepository<TrainerPayrollPayment, UUID> {

    List<TrainerPayrollPayment> findByUserIdAndTrainerIdOrderByPaymentDateDescCreatedAtDesc(UUID userId, UUID trainerId);

    List<TrainerPayrollPayment> findByUserIdAndPaymentDateBetweenOrderByPaymentDateDescCreatedAtDesc(
            UUID userId, LocalDate startDate, LocalDate endDate);

    List<TrainerPayrollPayment> findByUserIdAndTrainerIdAndPaymentDateBetweenOrderByPaymentDateDescCreatedAtDesc(
            UUID userId, UUID trainerId, LocalDate startDate, LocalDate endDate);

    Optional<TrainerPayrollPayment> findByIdAndUserId(UUID id, UUID userId);

    void deleteByTrainerId(UUID trainerId);
}

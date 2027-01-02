package com.example.prabhim.repository;

import java.math.BigDecimal;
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

import com.example.prabhim.entity.Trainer;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, UUID>, JpaSpecificationExecutor<Trainer> {

    Optional<Trainer> findByEmail(String email);

    Optional<Trainer> findByEmailIgnoreCase(String email);

    Optional<Trainer> findFirstByUserIdAndEmailIgnoreCase(UUID userId, String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUserIdAndEmailIgnoreCase(UUID userId, String email);

    Optional<Trainer> findByTrainerCode(String trainerCode);

    Optional<Trainer> findFirstByUserIdAndTrainerCodeIgnoreCase(UUID userId, String trainerCode);

    Optional<Trainer> findTopByOrderByTrainerCodeDesc();

    List<Trainer> findByStatusOrderByFullNameAsc(String status);

    List<Trainer> findByUserId(UUID userId);

    List<Trainer> findByUserIdAndStatusIgnoreCaseOrderByFullNameAsc(UUID userId, String status);

    @Query("SELECT t FROM Trainer t WHERE " +
            "t.user.id = :userId AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(t.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.trainerCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "t.phone LIKE CONCAT('%', :search, '%')) AND " +
            "(:status IS NULL OR :status = '' OR UPPER(:status) = 'ALL' OR UPPER(t.status) = UPPER(:status)) AND " +
            "(:specialization IS NULL OR :specialization = '' OR UPPER(:specialization) = 'ALL' OR LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :specialization, '%')))")
    Page<Trainer> searchTrainersByUserId(
            @Param("userId") UUID userId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("specialization") String specialization,
            Pageable pageable
    );

    @Query("SELECT t FROM Trainer t WHERE " +
            "t.user.id = :userId AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(t.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.trainerCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "t.phone LIKE CONCAT('%', :search, '%')) AND " +
            "(:status IS NULL OR :status = '' OR UPPER(:status) = 'ALL' OR UPPER(t.status) = UPPER(:status)) AND " +
            "(:specialization IS NULL OR :specialization = '' OR UPPER(:specialization) = 'ALL' OR LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :specialization, '%'))) AND " +
            "(:staffType IS NULL OR :staffType = '' OR UPPER(:staffType) = 'ALL' OR UPPER(COALESCE(t.staffType, 'TRAINER')) = UPPER(:staffType))")
    Page<Trainer> searchTrainersByUserIdAndStaffType(
            @Param("userId") UUID userId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("specialization") String specialization,
            @Param("staffType") String staffType,
            Pageable pageable
    );

    @Query("SELECT t FROM Trainer t WHERE " +
            "t.user.id = :userId AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(t.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.trainerCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "t.phone LIKE CONCAT('%', :search, '%')) AND " +
            "(:status IS NULL OR :status = '' OR UPPER(:status) = 'ALL' OR UPPER(t.status) = UPPER(:status)) AND " +
            "(:specialization IS NULL OR :specialization = '' OR UPPER(:specialization) = 'ALL' OR LOWER(COALESCE(t.specialization, '')) LIKE LOWER(CONCAT('%', :specialization, '%'))) AND " +
            "(:staffType IS NULL OR :staffType = '' OR UPPER(:staffType) = 'ALL' OR UPPER(COALESCE(t.staffType, 'TRAINER')) = UPPER(:staffType)) " +
            "ORDER BY t.trainerCode ASC")
    List<Trainer> findTrainersForExportByUserId(
            @Param("userId") UUID userId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("specialization") String specialization,
            @Param("staffType") String staffType
    );

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.user.id = :userId AND UPPER(COALESCE(t.staffType, 'TRAINER')) = UPPER(:staffType)")
    long countByUserIdAndStaffType(@Param("userId") UUID userId, @Param("staffType") String staffType);

    long countByUserId(UUID userId);

    long countByStatusIgnoreCase(String status);

    long countByUserIdAndStatusIgnoreCase(UUID userId, String status);

    @Query("SELECT COALESCE(SUM(t.monthlySalary), 0) FROM Trainer t WHERE t.user.id = :userId AND UPPER(t.status) = 'ACTIVE'")
    BigDecimal sumActiveMonthlySalaryByUserId(@Param("userId") UUID userId);

    @Query("SELECT COALESCE(SUM(t.monthlySalary), 0) FROM Trainer t WHERE t.user.id = :userId")
    BigDecimal sumTotalMonthlyPayrollByUserId(@Param("userId") UUID userId);

    @Query("SELECT COALESCE(SUM(t.monthlySalary), 0) FROM Trainer t WHERE UPPER(t.status) = 'ACTIVE'")
    BigDecimal sumActiveMonthlySalary();

    @Query("SELECT COALESCE(SUM(t.monthlySalary), 0) FROM Trainer t")
    BigDecimal sumTotalMonthlyPayroll();
}

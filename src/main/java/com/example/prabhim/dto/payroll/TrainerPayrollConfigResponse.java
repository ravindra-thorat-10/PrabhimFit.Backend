package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.TrainerPayrollConfig;

public class TrainerPayrollConfigResponse {

    private UUID id;
    private UUID userId;
    private UUID trainerId;
    private String tenantId;
    private String creatorEmail;
    private String payoutType;
    private BigDecimal salary;
    private String salaryCycle;
    private BigDecimal openingBalance;
    private String openingBalanceType;
    private BigDecimal lastMonthDue;
    private LocalDateTime updatedAt;

    public TrainerPayrollConfigResponse() {
    }

    public static TrainerPayrollConfigResponse fromEntity(TrainerPayrollConfig cfg) {
        TrainerPayrollConfigResponse resp = new TrainerPayrollConfigResponse();
        resp.setId(cfg.getId());
        if (cfg.getUser() != null) {
            resp.setUserId(cfg.getUser().getId());
        }
        if (cfg.getTrainer() != null) {
            resp.setTrainerId(cfg.getTrainer().getId());
        }
        resp.setTenantId(cfg.getTenantId());
        resp.setCreatorEmail(cfg.getCreatorEmail());
        resp.setPayoutType(cfg.getPayoutType());
        resp.setSalary(cfg.getSalary());
        resp.setSalaryCycle(cfg.getSalaryCycle());
        resp.setOpeningBalance(cfg.getOpeningBalance());
        resp.setOpeningBalanceType(cfg.getOpeningBalanceType());
        resp.setLastMonthDue(cfg.getLastMonthDue());
        resp.setUpdatedAt(cfg.getUpdatedAt());
        return resp;
    }

    public static TrainerPayrollConfigResponse defaultForTrainer(Trainer trainer, UUID userId, String email) {
        TrainerPayrollConfigResponse resp = new TrainerPayrollConfigResponse();
        resp.setUserId(userId);
        resp.setTrainerId(trainer.getId());
        resp.setTenantId(email);
        resp.setCreatorEmail(email);
        resp.setPayoutType("Monthly");
        resp.setSalary(trainer.getMonthlySalary() != null ? trainer.getMonthlySalary() : BigDecimal.ZERO);
        resp.setSalaryCycle("Date 1 of every month");
        resp.setOpeningBalance(BigDecimal.ZERO);
        resp.setOpeningBalanceType("TO_PAY");
        resp.setLastMonthDue(BigDecimal.ZERO);
        return resp;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(UUID trainerId) {
        this.trainerId = trainerId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getCreatorEmail() {
        return creatorEmail;
    }

    public void setCreatorEmail(String creatorEmail) {
        this.creatorEmail = creatorEmail;
    }

    public String getPayoutType() {
        return payoutType;
    }

    public void setPayoutType(String payoutType) {
        this.payoutType = payoutType;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getSalaryCycle() {
        return salaryCycle;
    }

    public void setSalaryCycle(String salaryCycle) {
        this.salaryCycle = salaryCycle;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }

    public String getOpeningBalanceType() {
        return openingBalanceType;
    }

    public void setOpeningBalanceType(String openingBalanceType) {
        this.openingBalanceType = openingBalanceType;
    }

    public BigDecimal getLastMonthDue() {
        return lastMonthDue;
    }

    public void setLastMonthDue(BigDecimal lastMonthDue) {
        this.lastMonthDue = lastMonthDue;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

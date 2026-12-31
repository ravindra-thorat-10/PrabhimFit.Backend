package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.example.prabhim.entity.TrainerPayrollPayment;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TrainerPayrollPaymentResponse {

    private UUID id;
    private UUID userId;
    private UUID trainerId;
    private String trainerName;
    private String type;
    private LocalDate date;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String method;
    private String remarks;
    private String tenantId;
    private String creatorEmail;
    private LocalDateTime createdAt;

    public TrainerPayrollPaymentResponse() {
    }

    public static TrainerPayrollPaymentResponse fromEntity(TrainerPayrollPayment p) {
        TrainerPayrollPaymentResponse resp = new TrainerPayrollPaymentResponse();
        resp.setId(p.getId());
        if (p.getUser() != null) {
            resp.setUserId(p.getUser().getId());
        }
        if (p.getTrainer() != null) {
            resp.setTrainerId(p.getTrainer().getId());
        }
        resp.setTrainerName(p.getTrainerName());
        resp.setType(p.getType());
        resp.setDate(p.getPaymentDate());
        resp.setPaymentDate(p.getPaymentDate());
        resp.setAmount(p.getAmount());
        resp.setMethod(p.getMethod());
        resp.setRemarks(p.getRemarks());
        resp.setTenantId(p.getTenantId());
        resp.setCreatorEmail(p.getCreatorEmail());
        resp.setCreatedAt(p.getCreatedAt());
        return resp;
    }

    public UUID getId() {
        return id;
    }

    @JsonProperty("_id")
    public UUID getMongoId() {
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

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

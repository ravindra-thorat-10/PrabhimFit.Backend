package com.example.prabhim.dto.plan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.prabhim.entity.MembershipPlan;
import com.fasterxml.jackson.annotation.JsonProperty;

public class MembershipPlanResponse {

    private UUID id;
    private String name;
    private String planName;
    private String planType;
    private String planTier;
    private String description;
    private BigDecimal price;
    private BigDecimal effectiveMonthlyPrice;
    private Integer durationMonths;
    private String durationLabel;
    private List<String> features;
    private String status;
    private long activeSubscriptions;
    private UUID userId;
    private String tenantId;
    private String creatorEmail;
    private String gymId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MembershipPlanResponse() {
    }

    public static MembershipPlanResponse fromEntity(MembershipPlan plan, long activeSubscriptions) {
        if (plan == null) {
            return null;
        }
        MembershipPlanResponse resp = new MembershipPlanResponse();
        resp.setId(plan.getId());
        resp.setName(plan.getName());
        resp.setPlanName(plan.getName());
        resp.setPlanType(plan.getPlanType());
        resp.setPlanTier(plan.getPlanTier());
        resp.setDescription(plan.getDescription());
        resp.setPrice(plan.getPrice());
        int months = (plan.getDurationMonths() != null && plan.getDurationMonths() > 0) ? plan.getDurationMonths() : 1;
        resp.setDurationMonths(months);
        resp.setDurationLabel(formatDuration(months));
        if (plan.getPrice() != null) {
            resp.setEffectiveMonthlyPrice(plan.getPrice().divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP));
        } else {
            resp.setEffectiveMonthlyPrice(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        resp.setFeatures(plan.getFeaturesList());
        resp.setStatus(plan.getStatus());
        resp.setActiveSubscriptions(activeSubscriptions);
        if (plan.getUser() != null) {
            resp.setUserId(plan.getUser().getId());
        }
        String ownerEmail = plan.getTenantId();
        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = plan.getCreatorEmail();
        }
        if ((ownerEmail == null || ownerEmail.isBlank()) && plan.getUser() != null && plan.getUser().getEmail() != null) {
            ownerEmail = plan.getUser().getEmail().trim().toLowerCase();
        }
        resp.setTenantId(ownerEmail != null ? ownerEmail : "");
        resp.setCreatorEmail(ownerEmail != null ? ownerEmail : "");
        resp.setGymId(ownerEmail != null ? ownerEmail : "");
        resp.setCreatedAt(plan.getCreatedAt());
        resp.setUpdatedAt(plan.getUpdatedAt());
        return resp;
    }

    private static String formatDuration(Integer months) {
        if (months == null || months <= 1) {
            return "1 Month";
        }
        return months + " Months";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public String getDurationLabel() {
        return durationLabel;
    }

    public void setDurationLabel(String durationLabel) {
        this.durationLabel = durationLabel;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getActiveSubscriptions() {
        return activeSubscriptions;
    }

    public void setActiveSubscriptions(long activeSubscriptions) {
        this.activeSubscriptions = activeSubscriptions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @JsonProperty("_id")
    public String get_id() {
        return id != null ? id.toString() : null;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanType() {
        return planType;
    }

    public String getCategory() {
        return planType;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public String getPlanTier() {
        return planTier;
    }

    public void setPlanTier(String planTier) {
        this.planTier = planTier;
    }

    public BigDecimal getEffectiveMonthlyPrice() {
        return effectiveMonthlyPrice;
    }

    public void setEffectiveMonthlyPrice(BigDecimal effectiveMonthlyPrice) {
        this.effectiveMonthlyPrice = effectiveMonthlyPrice;
    }

    public long getSubscriberCount() {
        return activeSubscriptions;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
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

    public String getGymId() {
        return gymId;
    }

    public void setGymId(String gymId) {
        this.gymId = gymId;
    }
}

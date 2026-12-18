package com.example.prabhim.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.example.prabhim.dto.DtoParsingUtils;
import com.example.prabhim.entity.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentRecordRequest {

    private UUID id;
    private UUID clientId;
    private UUID memberId;

    private String memberCode;

    @JsonAlias({"athleteName", "traineeName", "customerName"})
    private String memberName;

    private UUID membershipPlanId;

    @JsonAlias({"planName", "membershipPlanName", "associatedPlan"})
    private String planName;

    private String invoiceNumber;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    @JsonAlias({"feeAmount", "totalAmount"})
    private BigDecimal amount;

    @JsonAlias({"method", "mode", "paymentMode"})
    private String paymentMethod;

    @JsonAlias({"paymentStatus"})
    private PaymentStatus status = PaymentStatus.PAID;

    @JsonAlias({"date", "transactionDate"})
    private LocalDateTime paymentDate;

    @JsonAlias({"notes", "transactionNotes", "reference", "utrNumber", "voucherNotes"})
    private String description;

    @JsonAlias({"referenceNumber", "utr", "txnId"})
    private String transactionReference;

    public PaymentRecordRequest() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(Object id) {
        this.id = DtoParsingUtils.parseUuid(id);
    }

    public void set_id(Object id) {
        if (this.id == null) {
            this.id = DtoParsingUtils.parseUuid(id);
        }
    }

    public UUID getClientId() {
        return clientId != null ? clientId : id;
    }

    public void setClientId(Object clientId) {
        this.clientId = DtoParsingUtils.parseUuid(clientId);
    }

    public void setMember(Object member) {
        if (member instanceof Map<?, ?> map) {
            if (this.memberId == null) {
                Object idObj = map.get("id") != null ? map.get("id") : map.get("_id");
                this.memberId = DtoParsingUtils.parseUuid(idObj);
            }
            if ((this.memberCode == null || this.memberCode.trim().isEmpty()) && map.get("memberCode") != null) {
                this.memberCode = String.valueOf(map.get("memberCode")).trim();
            }
            if ((this.memberName == null || this.memberName.trim().isEmpty())) {
                Object fn = map.get("fullName") != null ? map.get("fullName") : map.get("name");
                if (fn != null) {
                    this.memberName = String.valueOf(fn).trim();
                }
            }
        }
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(Object memberId) {
        this.memberId = DtoParsingUtils.parseUuid(memberId);
    }

    public String getMemberCode() {
        return memberCode;
    }

    public void setMemberCode(String memberCode) {
        this.memberCode = memberCode;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public UUID getMembershipPlanId() {
        return membershipPlanId;
    }

    public void setMembershipPlanId(Object membershipPlanId) {
        this.membershipPlanId = DtoParsingUtils.parseUuid(membershipPlanId);
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(Object amount) {
        this.amount = DtoParsingUtils.parseBigDecimal(amount);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(Object status) {
        PaymentStatus parsed = DtoParsingUtils.parseEnum(PaymentStatus.class, status);
        if (parsed != null) {
            this.status = parsed;
        }
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Object paymentDate) {
        this.paymentDate = DtoParsingUtils.parseLocalDateTime(paymentDate);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}

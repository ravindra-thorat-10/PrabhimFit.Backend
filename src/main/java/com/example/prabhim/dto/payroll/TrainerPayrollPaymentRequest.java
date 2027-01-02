package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainerPayrollPaymentRequest {

    private String type;

    @JsonAlias({"paymentDate"})
    private String date;

    private BigDecimal amount;
    private String method;
    private String remarks;

    public TrainerPayrollPaymentRequest() {
    }

    public LocalDate resolvePaymentDate() {
        LocalDate parsed = DtoParsingUtils.parseLocalDate(date);
        return parsed != null ? parsed : LocalDate.now();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(Object amount) {
        this.amount = DtoParsingUtils.parseBigDecimal(amount);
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
}

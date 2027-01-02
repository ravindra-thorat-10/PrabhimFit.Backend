package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainerPayrollConfigRequest {

    private String payoutType;
    private BigDecimal salary;
    private String salaryCycle;
    private BigDecimal openingBalance;
    private String openingBalanceType;
    private BigDecimal lastMonthDue;

    public TrainerPayrollConfigRequest() {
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

    public void setSalary(Object salary) {
        this.salary = DtoParsingUtils.parseBigDecimal(salary);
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

    public void setOpeningBalance(Object openingBalance) {
        this.openingBalance = DtoParsingUtils.parseBigDecimal(openingBalance);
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

    public void setLastMonthDue(Object lastMonthDue) {
        this.lastMonthDue = DtoParsingUtils.parseBigDecimal(lastMonthDue);
    }
}

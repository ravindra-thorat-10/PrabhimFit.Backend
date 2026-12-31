package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.prabhim.dto.attendance.TrainerDailyAttendanceStatsResponse;

public class TrainerPayrollOverviewResponse {

    private String month;
    private LocalDate date;
    private TrainerDailyAttendanceStatsResponse dailyCounts;
    private List<TrainerPayrollSummaryResponse> rows;
    private BigDecimal totalLastMonthDue;
    private BigDecimal totalBalance;

    public TrainerPayrollOverviewResponse() {
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public TrainerDailyAttendanceStatsResponse getDailyCounts() {
        return dailyCounts;
    }

    public void setDailyCounts(TrainerDailyAttendanceStatsResponse dailyCounts) {
        this.dailyCounts = dailyCounts;
    }

    public List<TrainerPayrollSummaryResponse> getRows() {
        return rows;
    }

    public void setRows(List<TrainerPayrollSummaryResponse> rows) {
        this.rows = rows;
    }

    public BigDecimal getTotalLastMonthDue() {
        return totalLastMonthDue;
    }

    public void setTotalLastMonthDue(BigDecimal totalLastMonthDue) {
        this.totalLastMonthDue = totalLastMonthDue;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(BigDecimal totalBalance) {
        this.totalBalance = totalBalance;
    }
}

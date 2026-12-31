package com.example.prabhim.dto.payroll;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.example.prabhim.dto.attendance.AttendanceResponse;

public class TrainerPayrollSummaryResponse {

    private UUID userId;
    private UUID trainerId;
    private String trainerName;
    private String trainerCode;
    private String phone;
    private String role;
    private String month;
    private int daysInMonth;
    private String tenantId;
    private String creatorEmail;

    private TrainerPayrollConfigResponse config;

    private int presentDays;
    private int absentDays;
    private int halfDays;
    private int paidLeaveDays;
    private int weeklyOffDays;
    private double overtimeHours;

    private BigDecimal perDayRate;
    private BigDecimal presentPay;
    private BigDecimal halfDayPay;
    private BigDecimal paidLeavePay;
    private BigDecimal weeklyOffPay;
    private BigDecimal totalOvertimePay;
    private BigDecimal totalEarnings;
    private BigDecimal totalPayments;
    private BigDecimal advanceTotal;
    private BigDecimal lastMonthDue;
    private BigDecimal openingSigned;
    private BigDecimal balance;

    private AttendanceResponse todayRecord;
    private List<AttendanceResponse> attendanceRecords;
    private List<TrainerPayrollPaymentResponse> payments;

    public TrainerPayrollSummaryResponse() {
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

    public String getTrainerCode() {
        return trainerCode;
    }

    public void setTrainerCode(String trainerCode) {
        this.trainerCode = trainerCode;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getDaysInMonth() {
        return daysInMonth;
    }

    public void setDaysInMonth(int daysInMonth) {
        this.daysInMonth = daysInMonth;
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

    public TrainerPayrollConfigResponse getConfig() {
        return config;
    }

    public void setConfig(TrainerPayrollConfigResponse config) {
        this.config = config;
    }

    public int getPresentDays() {
        return presentDays;
    }

    public void setPresentDays(int presentDays) {
        this.presentDays = presentDays;
    }

    public int getAbsentDays() {
        return absentDays;
    }

    public void setAbsentDays(int absentDays) {
        this.absentDays = absentDays;
    }

    public int getHalfDays() {
        return halfDays;
    }

    public void setHalfDays(int halfDays) {
        this.halfDays = halfDays;
    }

    public int getPaidLeaveDays() {
        return paidLeaveDays;
    }

    public void setPaidLeaveDays(int paidLeaveDays) {
        this.paidLeaveDays = paidLeaveDays;
    }

    public int getWeeklyOffDays() {
        return weeklyOffDays;
    }

    public void setWeeklyOffDays(int weeklyOffDays) {
        this.weeklyOffDays = weeklyOffDays;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public BigDecimal getPerDayRate() {
        return perDayRate;
    }

    public void setPerDayRate(BigDecimal perDayRate) {
        this.perDayRate = perDayRate;
    }

    public BigDecimal getPresentPay() {
        return presentPay;
    }

    public void setPresentPay(BigDecimal presentPay) {
        this.presentPay = presentPay;
    }

    public BigDecimal getHalfDayPay() {
        return halfDayPay;
    }

    public void setHalfDayPay(BigDecimal halfDayPay) {
        this.halfDayPay = halfDayPay;
    }

    public BigDecimal getPaidLeavePay() {
        return paidLeavePay;
    }

    public void setPaidLeavePay(BigDecimal paidLeavePay) {
        this.paidLeavePay = paidLeavePay;
    }

    public BigDecimal getWeeklyOffPay() {
        return weeklyOffPay;
    }

    public void setWeeklyOffPay(BigDecimal weeklyOffPay) {
        this.weeklyOffPay = weeklyOffPay;
    }

    public BigDecimal getTotalOvertimePay() {
        return totalOvertimePay;
    }

    public void setTotalOvertimePay(BigDecimal totalOvertimePay) {
        this.totalOvertimePay = totalOvertimePay;
    }

    public BigDecimal getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(BigDecimal totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public BigDecimal getTotalPayments() {
        return totalPayments;
    }

    public void setTotalPayments(BigDecimal totalPayments) {
        this.totalPayments = totalPayments;
    }

    public BigDecimal getAdvanceTotal() {
        return advanceTotal;
    }

    public void setAdvanceTotal(BigDecimal advanceTotal) {
        this.advanceTotal = advanceTotal;
    }

    public BigDecimal getLastMonthDue() {
        return lastMonthDue;
    }

    public void setLastMonthDue(BigDecimal lastMonthDue) {
        this.lastMonthDue = lastMonthDue;
    }

    public BigDecimal getOpeningSigned() {
        return openingSigned;
    }

    public void setOpeningSigned(BigDecimal openingSigned) {
        this.openingSigned = openingSigned;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AttendanceResponse getTodayRecord() {
        return todayRecord;
    }

    public void setTodayRecord(AttendanceResponse todayRecord) {
        this.todayRecord = todayRecord;
    }

    public List<AttendanceResponse> getAttendanceRecords() {
        return attendanceRecords;
    }

    public void setAttendanceRecords(List<AttendanceResponse> attendanceRecords) {
        this.attendanceRecords = attendanceRecords;
    }

    public List<TrainerPayrollPaymentResponse> getPayments() {
        return payments;
    }

    public void setPayments(List<TrainerPayrollPaymentResponse> payments) {
        this.payments = payments;
    }
}

package com.example.prabhim.dto.attendance;

import java.time.LocalDate;

public class TrainerDailyAttendanceStatsResponse {

    private LocalDate date;
    private long presentCount;
    private long absentCount;
    private long halfDayCount;
    private long paidLeaveCount;
    private long weeklyOffCount;
    private long totalTrainers;

    public TrainerDailyAttendanceStatsResponse() {
    }

    public TrainerDailyAttendanceStatsResponse(
            LocalDate date,
            long presentCount,
            long absentCount,
            long halfDayCount,
            long paidLeaveCount,
            long weeklyOffCount,
            long totalTrainers) {
        this.date = date;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.halfDayCount = halfDayCount;
        this.paidLeaveCount = paidLeaveCount;
        this.weeklyOffCount = weeklyOffCount;
        this.totalTrainers = totalTrainers;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getPresentCount() {
        return presentCount;
    }

    public void setPresentCount(long presentCount) {
        this.presentCount = presentCount;
    }

    public long getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(long absentCount) {
        this.absentCount = absentCount;
    }

    public long getHalfDayCount() {
        return halfDayCount;
    }

    public void setHalfDayCount(long halfDayCount) {
        this.halfDayCount = halfDayCount;
    }

    public long getPaidLeaveCount() {
        return paidLeaveCount;
    }

    public void setPaidLeaveCount(long paidLeaveCount) {
        this.paidLeaveCount = paidLeaveCount;
    }

    public long getWeeklyOffCount() {
        return weeklyOffCount;
    }

    public void setWeeklyOffCount(long weeklyOffCount) {
        this.weeklyOffCount = weeklyOffCount;
    }

    public long getTotalTrainers() {
        return totalTrainers;
    }

    public void setTotalTrainers(long totalTrainers) {
        this.totalTrainers = totalTrainers;
    }
}

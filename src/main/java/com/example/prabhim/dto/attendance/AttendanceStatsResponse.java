package com.example.prabhim.dto.attendance;

import java.time.LocalDate;

public class AttendanceStatsResponse {

    private long onTimeCheckInsToday;
    private long lateArrivalsToday;
    private long totalRegisteredAthletes;
    private long currentlyInGym;
    private long checkedOutCount;
    private long absentCount;
    private long halfDayCount;
    private long paidLeaveCount;
    private long weeklyOffCount;
    private long totalRecords;
    private LocalDate selectedDate;

    public AttendanceStatsResponse() {
    }

    public long getOnTimeCheckInsToday() {
        return onTimeCheckInsToday;
    }

    public void setOnTimeCheckInsToday(long onTimeCheckInsToday) {
        this.onTimeCheckInsToday = onTimeCheckInsToday;
    }

    public long getLateArrivalsToday() {
        return lateArrivalsToday;
    }

    public void setLateArrivalsToday(long lateArrivalsToday) {
        this.lateArrivalsToday = lateArrivalsToday;
    }

    public long getTotalRegisteredAthletes() {
        return totalRegisteredAthletes;
    }

    public void setTotalRegisteredAthletes(long totalRegisteredAthletes) {
        this.totalRegisteredAthletes = totalRegisteredAthletes;
    }

    public long getCurrentlyInGym() {
        return currentlyInGym;
    }

    public void setCurrentlyInGym(long currentlyInGym) {
        this.currentlyInGym = currentlyInGym;
    }

    public long getCheckedOutCount() {
        return checkedOutCount;
    }

    public void setCheckedOutCount(long checkedOutCount) {
        this.checkedOutCount = checkedOutCount;
    }

    public long getCheckedOut() {
        return checkedOutCount;
    }

    public long getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(long absentCount) {
        this.absentCount = absentCount;
    }

    public long getAbsent() {
        return absentCount;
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

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDate selectedDate) {
        this.selectedDate = selectedDate;
    }

    public long getTotalMembers() {
        return totalRegisteredAthletes;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalRegisteredAthletes = totalMembers;
    }

    public long getPresentToday() {
        return onTimeCheckInsToday + lateArrivalsToday;
    }

    public long getCheckedInToday() {
        return onTimeCheckInsToday + lateArrivalsToday + halfDayCount;
    }

    public long getLateToday() {
        return lateArrivalsToday;
    }

    public long getActiveToday() {
        return currentlyInGym;
    }
}

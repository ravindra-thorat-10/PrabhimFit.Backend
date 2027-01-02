package com.example.prabhim.dto.attendance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainerAttendanceUpsertRequest {

    private UUID trainerId;
    private String trainerIdStr;

    @JsonAlias({"employeeId"})
    private String trainerCode;
    private String trainerName;

    @JsonAlias({"sessionDate"})
    private String date;
    private String sessionDateStr;

    private String status;
    private String checkInTime;
    private String checkOutTime;

    private Double overtimeHours;
    private BigDecimal overtimePay;
    private String overtimeNotes;

    private String notes;
    private String facility;
    private String verifiedBy;

    public TrainerAttendanceUpsertRequest() {
    }

    public UUID resolveTrainerId() {
        if (trainerId != null) {
            return trainerId;
        }
        return DtoParsingUtils.parseUuid(trainerIdStr);
    }

    public LocalDate resolveDate() {
        String raw = (date != null && !date.isBlank()) ? date : sessionDateStr;
        LocalDate parsed = DtoParsingUtils.parseLocalDate(raw);
        return parsed != null ? parsed : LocalDate.now();
    }

    public LocalDateTime resolveCheckInTime(LocalDate resolvedDate) {
        if (checkInTime == null || checkInTime.trim().isEmpty()) {
            return null;
        }
        if (checkInTime.contains("T")) {
            LocalDateTime dt = DtoParsingUtils.parseLocalDateTime(checkInTime);
            if (dt != null) {
                return dt;
            }
        }
        LocalTime t = parseTimeString(checkInTime);
        return t != null ? LocalDateTime.of(resolvedDate, t) : null;
    }

    public LocalDateTime resolveCheckOutTime(LocalDate resolvedDate) {
        if (checkOutTime == null || checkOutTime.trim().isEmpty()) {
            return null;
        }
        if (checkOutTime.contains("T")) {
            LocalDateTime dt = DtoParsingUtils.parseLocalDateTime(checkOutTime);
            if (dt != null) {
                return dt;
            }
        }
        LocalTime t = parseTimeString(checkOutTime);
        return t != null ? LocalDateTime.of(resolvedDate, t) : null;
    }

    private LocalTime parseTimeString(String raw) {
        String clean = raw.trim().toUpperCase(Locale.ROOT);
        try {
            if (clean.contains("AM") || clean.contains("PM")) {
                clean = clean.replaceAll("\\s+", " ");
                for (String pattern : new String[]{"hh:mm a", "h:mm a", "hh:mm:ss a", "h:mm:ss a"}) {
                    try {
                        return LocalTime.parse(clean, DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
                    } catch (Exception ignored) {
                    }
                }
            }
            for (String pattern : new String[]{"HH:mm:ss", "HH:mm", "H:mm"}) {
                try {
                    return LocalTime.parse(clean, DateTimeFormatter.ofPattern(pattern));
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Object trainerId) {
        this.trainerId = DtoParsingUtils.parseUuid(trainerId);
        if (this.trainerId == null && trainerId instanceof String s) {
            this.trainerIdStr = s;
        }
    }

    public String getTrainerIdStr() {
        return trainerIdStr;
    }

    public void setTrainerIdStr(String trainerIdStr) {
        this.trainerIdStr = trainerIdStr;
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public void setTrainerCode(String trainerCode) {
        this.trainerCode = trainerCode;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getSessionDateStr() {
        return sessionDateStr;
    }

    public void setSessionDateStr(String sessionDateStr) {
        this.sessionDateStr = sessionDateStr;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public Double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(Object overtimeHours) {
        BigDecimal bd = DtoParsingUtils.parseBigDecimal(overtimeHours);
        this.overtimeHours = bd != null ? bd.doubleValue() : null;
    }

    public BigDecimal getOvertimePay() {
        return overtimePay;
    }

    public void setOvertimePay(Object overtimePay) {
        this.overtimePay = DtoParsingUtils.parseBigDecimal(overtimePay);
    }

    public String getOvertimeNotes() {
        return overtimeNotes;
    }

    public void setOvertimeNotes(String overtimeNotes) {
        this.overtimeNotes = overtimeNotes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getFacility() {
        return facility;
    }

    public void setFacility(String facility) {
        this.facility = facility;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }
}

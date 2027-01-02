package com.example.prabhim.dto.attendance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AttendanceMarkRequest {

    private UUID id;
    private UUID memberId;
    private String memberIdStr;
    private String memberCode;
    private String member_code;
    private String memberName;

    private UUID trainerId;
    private String trainerIdStr;

    @JsonAlias({"employeeId"})
    private String trainerCode;
    private String trainerName;
    private Boolean isTrainerAttendance;

    private LocalDate sessionDate;
    private String sessionDateStr;
    private String date;

    private String checkInTime;
    private String checkOutTime;

    private String status = "PRESENT";
    private String facility;
    private String verifiedBy;
    private String notes;

    private Double overtimeHours;
    private BigDecimal overtimePay;
    private String overtimeNotes;

    private String tenantId;
    private String creatorEmail;
    private String gymId;

    public AttendanceMarkRequest() {
    }

    public UUID resolveMemberId() {
        if (memberId != null) {
            return memberId;
        }
        if (memberIdStr != null && !memberIdStr.trim().isEmpty()) {
            try {
                return UUID.fromString(memberIdStr.trim());
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public LocalDate resolveSessionDate() {
        if (sessionDate != null) {
            return sessionDate;
        }
        String str = sessionDateStr != null && !sessionDateStr.trim().isEmpty() ? sessionDateStr.trim() : date;
        if (str != null && !str.trim().isEmpty()) {
            String clean = str.trim();
            try {
                if (clean.contains("-")) {
                    String[] parts = clean.split("-");
                    if (parts[0].length() == 4) {
                        return LocalDate.parse(clean, DateTimeFormatter.ISO_LOCAL_DATE);
                    } else if (parts[2].length() == 4) {
                        return LocalDate.parse(clean, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return LocalDate.now();
    }

    public LocalDateTime resolveCheckInTime(LocalDate date) {
        if (checkInTime == null || checkInTime.trim().isEmpty()) {
            return LocalDateTime.of(date != null ? date : LocalDate.now(), LocalTime.now());
        }
        LocalDateTime fullDt = DtoParsingUtils.parseLocalDateTime(checkInTime);
        if (fullDt != null && checkInTime.contains("T")) {
            return fullDt;
        }
        LocalTime time = parseTimeString(checkInTime.trim());
        return time != null ? LocalDateTime.of(date != null ? date : LocalDate.now(), time) : null;
    }

    public LocalDateTime resolveCheckOutTime(LocalDate date) {
        if (checkOutTime == null || checkOutTime.trim().isEmpty()) {
            return null;
        }
        LocalDateTime fullDt = DtoParsingUtils.parseLocalDateTime(checkOutTime);
        if (fullDt != null && checkOutTime.contains("T")) {
            return fullDt;
        }
        LocalTime time = parseTimeString(checkOutTime.trim());
        return time != null ? LocalDateTime.of(date != null ? date : LocalDate.now(), time) : null;
    }

    private LocalTime parseTimeString(String s) {
        String clean = s.trim().toUpperCase(Locale.ROOT);
        try {
            if (clean.contains("AM") || clean.contains("PM")) {
                clean = clean.replaceAll("\\s+", " ");
                try {
                    return LocalTime.parse(clean, DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
                } catch (Exception e) {
                    return LocalTime.parse(clean, DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
                }
            } else if (clean.contains(":")) {
                if (clean.length() >= 8) {
                    return LocalTime.parse(clean.substring(0, 8), DateTimeFormatter.ofPattern("HH:mm:ss"));
                }
                return LocalTime.parse(clean, DateTimeFormatter.ofPattern("HH:mm"));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(Object memberId) {
        UUID parsed = DtoParsingUtils.parseUuid(memberId);
        if (parsed != null) {
            this.memberId = parsed;
        } else if (memberId instanceof String s && !s.trim().isEmpty() && this.memberIdStr == null) {
            this.memberIdStr = s.trim();
        }
    }

    public void setMember(Object member) {
        if (member instanceof Map<?, ?> map) {
            if (this.memberId == null) {
                Object idObj = map.get("id") != null ? map.get("id") : map.get("_id");
                setMemberId(idObj);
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

    public String getMemberIdStr() {
        return memberIdStr;
    }

    public void setMemberIdStr(String memberIdStr) {
        this.memberIdStr = memberIdStr;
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

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(Object sessionDate) {
        this.sessionDate = DtoParsingUtils.parseLocalDate(sessionDate);
    }

    public String getSessionDateStr() {
        return sessionDateStr;
    }

    public void setSessionDateStr(String sessionDateStr) {
        this.sessionDateStr = sessionDateStr;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMember_code() {
        return member_code;
    }

    public void setMember_code(String member_code) {
        this.member_code = member_code;
        if (this.memberCode == null || this.memberCode.trim().isEmpty()) {
            this.memberCode = member_code;
        }
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public UUID getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Object trainerId) {
        UUID parsed = DtoParsingUtils.parseUuid(trainerId);
        if (parsed != null) {
            this.trainerId = parsed;
        } else if (trainerId instanceof String s && !s.trim().isEmpty() && this.trainerIdStr == null) {
            this.trainerIdStr = s.trim();
        }
    }

    public UUID resolveTrainerId() {
        if (trainerId != null) {
            return trainerId;
        }
        if (trainerIdStr != null && !trainerIdStr.trim().isEmpty()) {
            return DtoParsingUtils.parseUuid(trainerIdStr);
        }
        return null;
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

    public Boolean getIsTrainerAttendance() {
        return isTrainerAttendance;
    }

    public void setIsTrainerAttendance(Object isTrainerAttendance) {
        this.isTrainerAttendance = DtoParsingUtils.parseBoolean(isTrainerAttendance);
    }

    public void setTrainer(Object trainer) {
        if (trainer instanceof Map<?, ?> map) {
            this.isTrainerAttendance = Boolean.TRUE;
            if (this.trainerId == null) {
                Object idObj = map.get("id") != null ? map.get("id") : map.get("_id");
                setTrainerId(idObj);
            }
            if (this.trainerCode == null || this.trainerCode.trim().isEmpty()) {
                Object codeObj = map.get("trainerCode") != null ? map.get("trainerCode") : map.get("employeeId");
                if (codeObj != null) {
                    this.trainerCode = String.valueOf(codeObj).trim();
                }
            }
            if (this.trainerName == null || this.trainerName.trim().isEmpty()) {
                Object fn = map.get("fullName") != null ? map.get("fullName") : map.get("name");
                if (fn != null) {
                    this.trainerName = String.valueOf(fn).trim();
                }
            }
        }
    }

    public String getGymId() {
        return gymId;
    }

    public void setGymId(String gymId) {
        this.gymId = gymId;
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
}

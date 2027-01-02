package com.example.prabhim.dto.attendance;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import com.example.prabhim.entity.Attendance;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AttendanceResponse {

    private UUID id;
    private UUID memberId;
    private String memberName;
    private String memberCode;
    private String memberAvatar;
    private String memberPhone;
    private AttendanceMemberSummary member;

    private UUID trainerId;
    private String trainerName;
    private String trainerCode;
    private boolean isTrainerAttendance;
    private AttendanceTrainerSummary trainer;

    private LocalDateTime checkInTime;
    private String checkInTimeFormatted;
    private LocalDateTime checkOutTime;
    private String checkOutTimeFormatted;
    private boolean checkedOut;
    private String status;
    private String verifiedBy;
    private String markedBy;
    private String facility;
    private String method;
    private String notes;
    private String date;
    private String sessionDateStr;
    private Double overtimeHours;
    private BigDecimal overtimePay;
    private String overtimeNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UUID userId;
    private String tenantId;
    private String creatorEmail;
    private String gymId;

    public AttendanceResponse() {
    }

    public static AttendanceResponse fromEntity(Attendance att) {
        if (att == null) {
            return null;
        }
        AttendanceResponse resp = new AttendanceResponse();
        resp.setId(att.getId());
        if (att.getMember() != null) {
            Member m = att.getMember();
            resp.setMemberId(m.getId());
            String fullName = ((m.getFirstName() != null ? m.getFirstName() : "") + " "
                    + (m.getLastName() != null ? m.getLastName() : "")).trim();
            resp.setMemberName(fullName);
            resp.setMemberCode(m.getMemberCode());
            resp.setMemberAvatar(m.getAvatar());
            resp.setMemberPhone(m.getPhone());
            resp.setMember(new AttendanceMemberSummary(m.getId(), fullName, m.getMemberCode(), m.getAvatar(), m.getPhone()));
        } else if (att.getTrainer() != null) {
            Trainer t = att.getTrainer();
            resp.setTrainerId(t.getId());
            resp.setTrainerName(t.getFullName());
            resp.setTrainerCode(t.getTrainerCode());
            resp.setIsTrainerAttendance(true);
            resp.setMemberName(t.getFullName());
            resp.setMemberCode(t.getTrainerCode());
            resp.setMemberAvatar(t.getAvatar());
            resp.setMemberPhone(t.getPhone());
            resp.setTrainer(new AttendanceTrainerSummary(
                    t.getId(), t.getFullName(), t.getTrainerCode(), t.getAvatar(), t.getPhone(), t.getSpecialization()));
        }
        if (Boolean.TRUE.equals(att.getIsTrainerAttendance())) {
            resp.setIsTrainerAttendance(true);
        }
        String resolvedStatus = att.getStatus() != null ? att.getStatus().toUpperCase(Locale.ROOT) : "PRESENT";
        boolean isOffDayStatus = "ABSENT".equals(resolvedStatus)
                || "PAID_LEAVE".equals(resolvedStatus)
                || "WEEKLY_OFF".equals(resolvedStatus);
        boolean isMidnightPlaceholder = att.getCheckInTime() != null
                && att.getCheckInTime().toLocalTime().equals(LocalTime.MIDNIGHT)
                && att.getCheckOutTime() == null
                && isOffDayStatus;

        if (att.getCheckInTime() != null) {
            resp.setDate(att.getCheckInTime().toLocalDate().toString());
            resp.setSessionDateStr(att.getCheckInTime().toLocalDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
            if (!isMidnightPlaceholder) {
                resp.setCheckInTime(att.getCheckInTime());
                resp.setCheckInTimeFormatted(formatTime(att.getCheckInTime()));
            } else {
                resp.setCheckInTime(null);
                resp.setCheckInTimeFormatted("");
            }
        }
        resp.setCheckOutTime(att.getCheckOutTime());
        if (att.getCheckOutTime() != null) {
            resp.setCheckOutTimeFormatted(formatTime(att.getCheckOutTime()));
            resp.setCheckedOut(true);
        } else {
            resp.setCheckedOut(false);
        }
        resp.setStatus(resolvedStatus);
        String verifier = att.getVerifiedBy() != null ? att.getVerifiedBy() : "Marcus Vance";
        resp.setVerifiedBy(verifier);
        resp.setMarkedBy(verifier);
        resp.setFacility(att.getFacility() != null ? att.getFacility() : "Downtown Flagship - Studio Turnstiles");
        resp.setMethod(att.getMethod() != null ? att.getMethod() : "RFID");
        resp.setNotes(att.getNotes());
        resp.setOvertimeHours(att.getOvertimeHours() != null ? att.getOvertimeHours() : 0.0);
        resp.setOvertimePay(att.getOvertimePay() != null ? att.getOvertimePay() : BigDecimal.ZERO);
        resp.setOvertimeNotes(att.getOvertimeNotes());
        resp.setCreatedAt(att.getCreatedAt());
        resp.setUpdatedAt(att.getUpdatedAt());

        if (att.getUser() != null) {
            resp.setUserId(att.getUser().getId());
        }
        String ownerEmail = att.getTenantId();
        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = att.getCreatorEmail();
        }
        if ((ownerEmail == null || ownerEmail.isBlank()) && att.getUser() != null && att.getUser().getEmail() != null) {
            ownerEmail = att.getUser().getEmail().trim().toLowerCase();
        }
        resp.setTenantId(ownerEmail != null ? ownerEmail : "");
        resp.setCreatorEmail(ownerEmail != null ? ownerEmail : "");
        resp.setGymId(ownerEmail != null ? ownerEmail : "");

        return resp;
    }

    public static class AttendanceMemberSummary {
        private UUID id;
        private String fullName;
        private String memberCode;
        private String avatar;
        private String phone;

        public AttendanceMemberSummary() {
        }

        public AttendanceMemberSummary(UUID id, String fullName, String memberCode, String avatar, String phone) {
            this.id = id;
            this.fullName = fullName;
            this.memberCode = memberCode;
            this.avatar = avatar;
            this.phone = phone;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getMemberCode() {
            return memberCode;
        }

        public void setMemberCode(String memberCode) {
            this.memberCode = memberCode;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static class AttendanceTrainerSummary {
        private UUID id;
        private String fullName;
        private String trainerCode;
        private String avatar;
        private String phone;
        private String specialization;

        public AttendanceTrainerSummary() {
        }

        public AttendanceTrainerSummary(UUID id, String fullName, String trainerCode, String avatar, String phone, String specialization) {
            this.id = id;
            this.fullName = fullName;
            this.trainerCode = trainerCode;
            this.avatar = avatar;
            this.phone = phone;
            this.specialization = specialization;
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        @JsonProperty("_id")
        public String get_id() {
            return id != null ? id.toString() : null;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getTrainerCode() {
            return trainerCode;
        }

        public void setTrainerCode(String trainerCode) {
            this.trainerCode = trainerCode;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getSpecialization() {
            return specialization;
        }

        public void setSpecialization(String specialization) {
            this.specialization = specialization;
        }
    }

    private static String formatTime(LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(UUID memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberCode() {
        return memberCode;
    }

    public void setMemberCode(String memberCode) {
        this.memberCode = memberCode;
    }

    public String getMemberAvatar() {
        return memberAvatar;
    }

    public void setMemberAvatar(String memberAvatar) {
        this.memberAvatar = memberAvatar;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public void setMemberPhone(String memberPhone) {
        this.memberPhone = memberPhone;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckInTimeFormatted() {
        return checkInTimeFormatted;
    }

    public void setCheckInTimeFormatted(String checkInTimeFormatted) {
        this.checkInTimeFormatted = checkInTimeFormatted;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public String getCheckOutTimeFormatted() {
        return checkOutTimeFormatted;
    }

    public void setCheckOutTimeFormatted(String checkOutTimeFormatted) {
        this.checkOutTimeFormatted = checkOutTimeFormatted;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public void setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public String getFacility() {
        return facility;
    }

    public void setFacility(String facility) {
        this.facility = facility;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public AttendanceMemberSummary getMember() {
        return member;
    }

    public void setMember(AttendanceMemberSummary member) {
        this.member = member;
    }

    public String getMarkedBy() {
        return markedBy != null ? markedBy : verifiedBy;
    }

    public void setMarkedBy(String markedBy) {
        this.markedBy = markedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    @JsonProperty("isTrainerAttendance")
    public boolean isTrainerAttendance() {
        return isTrainerAttendance;
    }

    public void setIsTrainerAttendance(boolean isTrainerAttendance) {
        this.isTrainerAttendance = isTrainerAttendance;
    }

    public AttendanceTrainerSummary getTrainer() {
        return trainer;
    }

    public void setTrainer(AttendanceTrainerSummary trainer) {
        this.trainer = trainer;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(Double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public BigDecimal getOvertimePay() {
        return overtimePay;
    }

    public void setOvertimePay(BigDecimal overtimePay) {
        this.overtimePay = overtimePay;
    }

    public String getOvertimeNotes() {
        return overtimeNotes;
    }

    public void setOvertimeNotes(String overtimeNotes) {
        this.overtimeNotes = overtimeNotes;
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
}

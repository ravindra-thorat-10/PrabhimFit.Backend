package com.example.prabhim.dto.trainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.example.prabhim.entity.Trainer;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TrainerResponse {

    private UUID id;
    private String trainerCode;
    private String fullName;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String specialization;
    private String experience;
    private BigDecimal monthlySalary;
    private String monthlySalaryFormatted;
    private String shift;
    private LocalDate joiningDate;
    private String bio;
    private String avatar;
    private String profileImage;
    private String status;
    private String staffType;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;
    private EmergencyContactSummary emergencyContact;
    private long assignedClientsCount;
    private long assignedMembersCount;
    private long assignedMembers;
    private String name;
    private BigDecimal salary;
    private String availability;
    private UUID userId;
    private String tenantId;
    private String creatorEmail;
    private String gymId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TrainerResponse() {
    }

    public static TrainerResponse fromEntity(Trainer trainer, long assignedClientsCount) {
        if (trainer == null) {
            return null;
        }
        TrainerResponse resp = new TrainerResponse();
        resp.setId(trainer.getId());
        resp.setTrainerCode(trainer.getTrainerCode());
        resp.setFullName(trainer.getFullName());
        resp.setName(trainer.getFullName());
        resp.setFirstName(trainer.getFirstName());
        resp.setLastName(trainer.getLastName());
        resp.setEmail(trainer.getEmail());
        resp.setPhone(trainer.getPhone());
        resp.setSpecialization(trainer.getSpecialization());
        resp.setExperience(trainer.getExperience());
        resp.setMonthlySalary(trainer.getMonthlySalary());
        resp.setSalary(trainer.getMonthlySalary());
        if (trainer.getMonthlySalary() != null) {
            resp.setMonthlySalaryFormatted(TrainerStatsResponse.formatInr(trainer.getMonthlySalary()));
        }
        resp.setShift(trainer.getShift());
        resp.setAvailability(trainer.getShift());
        resp.setJoiningDate(trainer.getJoiningDate());
        resp.setBio(trainer.getBio());
        resp.setAvatar(trainer.getAvatar());
        resp.setProfileImage(trainer.getAvatar());
        resp.setStatus(trainer.getStatus());
        String resolvedStaffType = (trainer.getStaffType() != null && !trainer.getStaffType().isBlank())
                ? trainer.getStaffType().trim().toUpperCase()
                : "TRAINER";
        resp.setStaffType(resolvedStaffType);
        String ecName = trainer.getEmergencyContactName() != null ? trainer.getEmergencyContactName() : "";
        String ecPhone = trainer.getEmergencyContactPhone() != null ? trainer.getEmergencyContactPhone() : "";
        String ecRel = trainer.getEmergencyContactRelation() != null ? trainer.getEmergencyContactRelation() : "";
        resp.setEmergencyContactName(ecName);
        resp.setEmergencyContactPhone(ecPhone);
        resp.setEmergencyContactRelation(ecRel);
        resp.setEmergencyContact(new EmergencyContactSummary(ecName, ecPhone, ecRel));
        resp.setAssignedClientsCount(assignedClientsCount);
        resp.setAssignedMembersCount(assignedClientsCount);
        resp.setAssignedMembers(assignedClientsCount);

        if (trainer.getUser() != null) {
            resp.setUserId(trainer.getUser().getId());
        }

        String ownerEmail = trainer.getTenantId();
        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = trainer.getCreatorEmail();
        }
        if ((ownerEmail == null || ownerEmail.isBlank()) && trainer.getUser() != null && trainer.getUser().getEmail() != null) {
            ownerEmail = trainer.getUser().getEmail().trim().toLowerCase();
        }
        resp.setTenantId(ownerEmail != null ? ownerEmail : "");
        resp.setCreatorEmail(ownerEmail != null ? ownerEmail : "");
        resp.setGymId(ownerEmail != null ? ownerEmail : "");

        resp.setCreatedAt(trainer.getCreatedAt());
        resp.setUpdatedAt(trainer.getUpdatedAt());
        return resp;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public void setTrainerCode(String trainerCode) {
        this.trainerCode = trainerCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(BigDecimal monthlySalary) {
        this.monthlySalary = monthlySalary;
    }

    public String getMonthlySalaryFormatted() {
        return monthlySalaryFormatted;
    }

    public void setMonthlySalaryFormatted(String monthlySalaryFormatted) {
        this.monthlySalaryFormatted = monthlySalaryFormatted;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getAssignedClientsCount() {
        return assignedClientsCount;
    }

    public void setAssignedClientsCount(long assignedClientsCount) {
        this.assignedClientsCount = assignedClientsCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public long getAssignedMembersCount() {
        return assignedMembersCount;
    }

    public void setAssignedMembersCount(long assignedMembersCount) {
        this.assignedMembersCount = assignedMembersCount;
    }

    public long getAssignedMembers() {
        return assignedMembers;
    }

    public void setAssignedMembers(long assignedMembers) {
        this.assignedMembers = assignedMembers;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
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

    @JsonProperty("_id")
    public String get_id() {
        return id != null ? id.toString() : null;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getStaffType() {
        return staffType;
    }

    public String getRoleCategory() {
        return staffType;
    }

    public void setStaffType(String staffType) {
        this.staffType = staffType;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public String getEmergencyContactRelation() {
        return emergencyContactRelation;
    }

    public void setEmergencyContactRelation(String emergencyContactRelation) {
        this.emergencyContactRelation = emergencyContactRelation;
    }

    public EmergencyContactSummary getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(EmergencyContactSummary emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public static class EmergencyContactSummary {
        private String name;
        private String phone;
        private String relation;

        public EmergencyContactSummary() {
        }

        public EmergencyContactSummary(String name, String phone, String relation) {
            this.name = name;
            this.phone = phone;
            this.relation = relation;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getRelation() {
            return relation;
        }

        public void setRelation(String relation) {
            this.relation = relation;
        }
    }
}

package com.example.prabhim.dto.trainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainerCreateRequest {

    private String trainerFullName;
    private String fullName;
    private String name;
    private String firstName;
    private String lastName;
    private String first_name;
    private String last_name;

    private String avatar;
    private String profileImage;
    private String trainerCode;

    @JsonAlias({"roleCategory"})
    private String staffType;

    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelation;

    @Email(message = "Please provide a valid email address")
    private String email;
    private String emailAddress;

    private String phone;
    private String phoneNumber;

    private String specialization;

    private String experience;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal monthlySalary;
    private BigDecimal salary;

    private String shift;
    private String availability;

    private LocalDate joiningDate;
    private String joiningDateStr;

    private String bio;
    private String professionalBio;

    private String status = "ACTIVE";

    private String tenantId;
    private String creatorEmail;
    private String gymId;

    public TrainerCreateRequest() {
    }

    public String resolveFullName() {
        if (trainerFullName != null && !trainerFullName.trim().isEmpty()) {
            return trainerFullName.trim();
        }
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName.trim();
        }
        if (name != null && !name.trim().isEmpty()) {
            return name.trim();
        }
        String f = firstName != null && !firstName.trim().isEmpty() ? firstName : first_name;
        String l = lastName != null && !lastName.trim().isEmpty() ? lastName : last_name;
        if (f != null && !f.trim().isEmpty()) {
            return (f + " " + (l != null ? l : "")).trim();
        }
        return "New Trainer";
    }

    public String resolveEmail() {
        if (email != null && !email.trim().isEmpty()) {
            return email.trim();
        }
        if (emailAddress != null && !emailAddress.trim().isEmpty()) {
            return emailAddress.trim();
        }
        return null;
    }

    public String resolvePhone() {
        if (phone != null && !phone.trim().isEmpty()) {
            return phone.trim();
        }
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            return phoneNumber.trim();
        }
        return null;
    }

    public String resolveShift() {
        if (shift != null && !shift.trim().isEmpty()) {
            return shift.trim();
        }
        if (availability != null && !availability.trim().isEmpty()) {
            return availability.trim();
        }
        return "Full Time (06:00 - 22:00)";
    }

    public String resolveBio() {
        if (bio != null && !bio.trim().isEmpty()) {
            return bio.trim();
        }
        if (professionalBio != null && !professionalBio.trim().isEmpty()) {
            return professionalBio.trim();
        }
        return null;
    }

    public String resolveStaffType() {
        if (staffType == null || staffType.trim().isEmpty()) {
            return "TRAINER";
        }
        String norm = staffType.trim().toUpperCase(Locale.ROOT);
        return "STAFF".equals(norm) ? "STAFF" : "TRAINER";
    }

    public String resolveAvatar() {
        if (avatar != null && !avatar.trim().isEmpty()) {
            return avatar.trim();
        }
        if (profileImage != null && !profileImage.trim().isEmpty()) {
            return profileImage.trim();
        }
        return null;
    }

    public String resolveEmergencyContactName() {
        return emergencyContactName != null && !emergencyContactName.trim().isEmpty()
                ? emergencyContactName.trim() : null;
    }

    public String resolveEmergencyContactPhone() {
        return emergencyContactPhone != null && !emergencyContactPhone.trim().isEmpty()
                ? emergencyContactPhone.trim() : null;
    }

    public String resolveEmergencyContactRelation() {
        return emergencyContactRelation != null && !emergencyContactRelation.trim().isEmpty()
                ? emergencyContactRelation.trim() : null;
    }

    public LocalDate resolveJoiningDate() {
        if (joiningDate != null) {
            return joiningDate;
        }
        if (joiningDateStr != null && !joiningDateStr.trim().isEmpty()) {
            String str = joiningDateStr.trim();
            try {
                if (str.contains("-")) {
                    String[] parts = str.split("-");
                    if (parts[0].length() == 4) {
                        return LocalDate.parse(str, DateTimeFormatter.ISO_LOCAL_DATE);
                    } else if (parts[2].length() == 4) {
                        return LocalDate.parse(str, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return LocalDate.now();
    }

    public String getTrainerFullName() {
        return trainerFullName;
    }

    public void setTrainerFullName(String trainerFullName) {
        this.trainerFullName = trainerFullName;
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
        this.email = email != null ? email.trim() : null;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress != null ? emailAddress.trim() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public void setMonthlySalary(Object monthlySalary) {
        BigDecimal parsed = DtoParsingUtils.parseBigDecimal(monthlySalary);
        if (parsed != null || this.monthlySalary == null) {
            this.monthlySalary = parsed;
        }
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(Object joiningDate) {
        LocalDate parsed = DtoParsingUtils.parseLocalDate(joiningDate);
        if (parsed != null || this.joiningDate == null) {
            this.joiningDate = parsed;
        }
    }

    public String getJoiningDateStr() {
        return joiningDateStr;
    }

    public void setJoiningDateStr(String joiningDateStr) {
        this.joiningDateStr = joiningDateStr;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfessionalBio() {
        return professionalBio;
    }

    public void setProfessionalBio(String professionalBio) {
        this.professionalBio = professionalBio;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        if (this.fullName == null || this.fullName.trim().isEmpty()) {
            this.fullName = name;
        }
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
        if (this.firstName == null || this.firstName.trim().isEmpty()) {
            this.firstName = first_name;
        }
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
        if (this.lastName == null || this.lastName.trim().isEmpty()) {
            this.lastName = last_name;
        }
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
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

    public void setEmergencyContact(Object emergencyContact) {
        if (emergencyContact instanceof Map<?, ?> map) {
            if ((this.emergencyContactName == null || this.emergencyContactName.isBlank()) && map.get("name") != null) {
                this.emergencyContactName = String.valueOf(map.get("name")).trim();
            }
            if ((this.emergencyContactPhone == null || this.emergencyContactPhone.isBlank()) && map.get("phone") != null) {
                this.emergencyContactPhone = String.valueOf(map.get("phone")).trim();
            }
            if ((this.emergencyContactRelation == null || this.emergencyContactRelation.isBlank()) && map.get("relation") != null) {
                this.emergencyContactRelation = String.valueOf(map.get("relation")).trim();
            }
        }
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public void setTrainerCode(String trainerCode) {
        this.trainerCode = trainerCode;
    }

    public BigDecimal getSalary() {
        return salary != null ? salary : monthlySalary;
    }

    public void setSalary(Object salary) {
        BigDecimal parsed = DtoParsingUtils.parseBigDecimal(salary);
        this.salary = parsed;
        if (parsed != null && this.monthlySalary == null) {
            this.monthlySalary = parsed;
        }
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
}

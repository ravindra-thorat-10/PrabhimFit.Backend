package com.example.prabhim.dto.member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.example.prabhim.entity.enums.Gender;
import com.example.prabhim.entity.enums.MemberStatus;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MemberCreateRequest {

    private String memberCode;

    private String fullName;

    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private LocalDate joinDate;
    private MemberStatus status;
    private String profileImage;
    private UUID trainerId;

    // Membership details
    private String planName;
    private String planType;
    private Integer planDurationMonths;
    private BigDecimal planPrice;
    private LocalDate startDate;
    private LocalDate endDate;

    // Payment details
    private Boolean recordPayment;
    private BigDecimal amountReceived;
    private String paymentMethod;

    public MemberCreateRequest() {
    }

    public String getMemberCode() {
        return memberCode;
    }

    public void setMemberCode(String memberCode) {
        this.memberCode = memberCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFirstName() {
        if ((firstName == null || firstName.trim().isEmpty()) && fullName != null && !fullName.trim().isEmpty()) {
            String trimmed = fullName.trim();
            int spaceIdx = trimmed.indexOf(" ");
            return spaceIdx > 0 ? trimmed.substring(0, spaceIdx) : trimmed;
        }
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        if ((lastName == null || lastName.trim().isEmpty()) && fullName != null && !fullName.trim().isEmpty()) {
            String trimmed = fullName.trim();
            int spaceIdx = trimmed.indexOf(" ");
            return spaceIdx > 0 ? trimmed.substring(spaceIdx + 1).trim() : "";
        }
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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Object dateOfBirth) {
        LocalDate parsed = MemberPayloadParser.parseLocalDate(dateOfBirth);
        if (parsed != null || this.dateOfBirth == null) {
            this.dateOfBirth = parsed;
        }
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Object gender) {
        this.gender = MemberPayloadParser.parseGender(gender);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public LocalDate getJoinDate() {
        if (joinDate == null && startDate != null) {
            return startDate;
        }
        return joinDate;
    }

    public void setJoinDate(Object joinDate) {
        this.joinDate = MemberPayloadParser.parseLocalDate(joinDate);
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(Object status) {
        this.status = MemberPayloadParser.parseMemberStatus(status);
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public UUID getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Object trainerId) {
        UUID parsed = MemberPayloadParser.parseUuid(trainerId);
        if (parsed != null) {
            this.trainerId = parsed;
        }
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanType() {
        return planType;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public Integer getPlanDurationMonths() {
        return planDurationMonths;
    }

    public void setPlanDurationMonths(Object planDurationMonths) {
        Integer parsed = MemberPayloadParser.parseInteger(planDurationMonths);
        if (parsed != null || this.planDurationMonths == null) {
            this.planDurationMonths = parsed;
        }
    }

    public BigDecimal getPlanPrice() {
        return planPrice;
    }

    public void setPlanPrice(Object planPrice) {
        BigDecimal parsed = MemberPayloadParser.parseBigDecimal(planPrice);
        if (parsed != null || this.planPrice == null) {
            this.planPrice = parsed;
        }
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(Object startDate) {
        this.startDate = MemberPayloadParser.parseLocalDate(startDate);
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(Object endDate) {
        this.endDate = MemberPayloadParser.parseLocalDate(endDate);
    }

    public Boolean getRecordPayment() {
        return recordPayment;
    }

    public void setRecordPayment(Object recordPayment) {
        this.recordPayment = MemberPayloadParser.parseBoolean(recordPayment);
    }

    public BigDecimal getAmountReceived() {
        return amountReceived;
    }

    public void setAmountReceived(Object amountReceived) {
        BigDecimal parsed = MemberPayloadParser.parseBigDecimal(amountReceived);
        if (parsed != null || this.amountReceived == null) {
            this.amountReceived = parsed;
        }
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    // Frontend Aliases & Tolerances
    public String getAvatar() {
        return profileImage;
    }

    public void setAvatar(String avatar) {
        if (this.profileImage == null || this.profileImage.trim().isEmpty()) {
            this.profileImage = avatar;
        }
    }

    public LocalDate getDob() {
        return dateOfBirth;
    }

    public void setDob(Object dob) {
        if (this.dateOfBirth == null) {
            this.dateOfBirth = MemberPayloadParser.parseLocalDate(dob);
        }
    }

    public BigDecimal getPaidAmount() {
        return amountReceived;
    }

    public void setPaidAmount(Object paidAmount) {
        if (this.amountReceived == null) {
            this.amountReceived = MemberPayloadParser.parseBigDecimal(paidAmount);
        }
    }

    public BigDecimal getPrice() {
        return planPrice;
    }

    public void setPrice(Object price) {
        if (this.planPrice == null) {
            this.planPrice = MemberPayloadParser.parseBigDecimal(price);
        }
    }

    public Integer getDurationMonths() {
        return planDurationMonths;
    }

    public void setDurationMonths(Object durationMonths) {
        if (this.planDurationMonths == null) {
            this.planDurationMonths = MemberPayloadParser.parseInteger(durationMonths);
        }
    }

    public void setAssignedTrainer(Object trainer) {
        if (this.trainerId == null) {
            this.trainerId = MemberPayloadParser.parseUuid(trainer);
        }
    }

    public void setEmergencyContact(Object contact) {
        MemberPayloadParser.extractEmergencyContact(
                contact,
                () -> this.emergencyContactName,
                val -> this.emergencyContactName = val,
                () -> this.emergencyContactPhone,
                val -> this.emergencyContactPhone = val
        );
    }
}

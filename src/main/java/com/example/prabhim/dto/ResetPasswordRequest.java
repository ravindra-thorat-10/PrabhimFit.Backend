package com.example.prabhim.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResetPasswordRequest {

    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "OTP is required")
    @JsonAlias({"otp", "token", "code"})
    private String otp;

    @NotBlank(message = "New password is required")
    @JsonProperty("new_password")
    @JsonAlias({"new_password", "newPassword", "password"})
    private String newPassword;

    @JsonProperty("confirm_password")
    @JsonAlias({"confirm_password", "confirmPassword", "password_confirm"})
    private String confirmPassword;

    public ResetPasswordRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}

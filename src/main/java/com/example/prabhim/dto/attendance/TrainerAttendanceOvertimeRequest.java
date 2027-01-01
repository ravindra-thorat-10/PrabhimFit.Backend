package com.example.prabhim.dto.attendance;

import java.math.BigDecimal;

import com.example.prabhim.dto.DtoParsingUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainerAttendanceOvertimeRequest {

    private Double overtimeHours;
    private BigDecimal overtimePay;
    private String overtimeNotes;

    public TrainerAttendanceOvertimeRequest() {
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

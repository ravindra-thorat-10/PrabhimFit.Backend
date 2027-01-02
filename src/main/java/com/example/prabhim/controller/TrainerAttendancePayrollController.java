package com.example.prabhim.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.prabhim.dto.ApiResponse;
import com.example.prabhim.dto.DtoParsingUtils;
import com.example.prabhim.dto.attendance.AttendanceResponse;
import com.example.prabhim.dto.attendance.TrainerAttendanceOvertimeRequest;
import com.example.prabhim.dto.attendance.TrainerAttendanceUpsertRequest;
import com.example.prabhim.dto.attendance.TrainerDailyAttendanceStatsResponse;
import com.example.prabhim.dto.payroll.TrainerPayrollConfigRequest;
import com.example.prabhim.dto.payroll.TrainerPayrollConfigResponse;
import com.example.prabhim.dto.payroll.TrainerPayrollOverviewResponse;
import com.example.prabhim.dto.payroll.TrainerPayrollPaymentRequest;
import com.example.prabhim.dto.payroll.TrainerPayrollPaymentResponse;
import com.example.prabhim.dto.payroll.TrainerPayrollSummaryResponse;
import com.example.prabhim.service.TrainerAttendancePayrollService;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class TrainerAttendancePayrollController {

    private final TrainerAttendancePayrollService service;

    public TrainerAttendancePayrollController(TrainerAttendancePayrollService service) {
        this.service = service;
    }

    // --- Trainer Daily Attendance ---

    @GetMapping({"/attendance/trainer", "/attendance/trainer/"})
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getTrainerAttendance(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) UUID trainerId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        LocalDate parsedDate = parseOptionalDate(date);
        LocalDate parsedStart = parseOptionalDate(startDate);
        LocalDate parsedEnd = parseOptionalDate(endDate);
        YearMonth parsedMonth = parseOptionalMonth(month);

        List<AttendanceResponse> results = service.getTrainerAttendance(
                parsedDate, parsedMonth, parsedStart, parsedEnd, trainerId, status, search);
        return ResponseEntity.ok(ApiResponse.success("Trainer attendance records retrieved successfully", results));
    }

    @PostMapping({"/attendance/trainer", "/attendance/trainer/"})
    public ResponseEntity<ApiResponse<AttendanceResponse>> upsertTrainerAttendancePost(
            @RequestBody TrainerAttendanceUpsertRequest request) {
        AttendanceResponse resp = service.upsertTrainerAttendance(request);
        return ResponseEntity.ok(ApiResponse.success("Trainer attendance saved successfully", resp));
    }

    @PutMapping({"/attendance/trainer", "/attendance/trainer/"})
    public ResponseEntity<ApiResponse<AttendanceResponse>> upsertTrainerAttendancePut(
            @RequestBody TrainerAttendanceUpsertRequest request) {
        AttendanceResponse resp = service.upsertTrainerAttendance(request);
        return ResponseEntity.ok(ApiResponse.success("Trainer attendance saved successfully", resp));
    }

    @GetMapping({"/attendance/trainer/stats", "/attendance/trainer/stats/"})
    public ResponseEntity<ApiResponse<TrainerDailyAttendanceStatsResponse>> getTrainerDailyStats(
            @RequestParam(required = false) String date) {
        LocalDate parsedDate = parseOptionalDate(date);
        if (parsedDate == null) {
            parsedDate = LocalDate.now();
        }
        TrainerDailyAttendanceStatsResponse stats = service.getTrainerDailyStats(parsedDate);
        return ResponseEntity.ok(ApiResponse.success("Trainer attendance stats retrieved successfully", stats));
    }

    @PutMapping({"/attendance/{id}/overtime", "/attendance/{id}/overtime/"})
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateOvertimePut(
            @PathVariable UUID id,
            @RequestBody TrainerAttendanceOvertimeRequest request) {
        AttendanceResponse resp = service.updateOvertime(id, request);
        return ResponseEntity.ok(ApiResponse.success("Overtime updated successfully", resp));
    }

    @PatchMapping({"/attendance/{id}/overtime", "/attendance/{id}/overtime/"})
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateOvertimePatch(
            @PathVariable UUID id,
            @RequestBody TrainerAttendanceOvertimeRequest request) {
        AttendanceResponse resp = service.updateOvertime(id, request);
        return ResponseEntity.ok(ApiResponse.success("Overtime updated successfully", resp));
    }

    // --- Trainer Payroll Configuration ---

    @GetMapping({"/trainers/{trainerId}/payroll-config", "/trainers/{trainerId}/payroll-config/"})
    public ResponseEntity<ApiResponse<TrainerPayrollConfigResponse>> getPayrollConfig(
            @PathVariable UUID trainerId) {
        TrainerPayrollConfigResponse config = service.getPayrollConfig(trainerId);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll config retrieved successfully", config));
    }

    @PutMapping({"/trainers/{trainerId}/payroll-config", "/trainers/{trainerId}/payroll-config/"})
    public ResponseEntity<ApiResponse<TrainerPayrollConfigResponse>> savePayrollConfig(
            @PathVariable UUID trainerId,
            @RequestBody TrainerPayrollConfigRequest request) {
        TrainerPayrollConfigResponse config = service.savePayrollConfig(trainerId, request);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll config saved successfully", config));
    }

    // --- Trainer Payroll Calculations & Overview ---

    @GetMapping({"/trainers/payroll", "/trainers/payroll/"})
    public ResponseEntity<ApiResponse<TrainerPayrollOverviewResponse>> getPayrollOverview(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        YearMonth parsedMonth = parseOptionalMonth(month);
        if (parsedMonth == null) {
            parsedMonth = YearMonth.now();
        }
        LocalDate parsedDate = parseOptionalDate(date);
        if (parsedDate == null) {
            parsedDate = LocalDate.now();
        }
        TrainerPayrollOverviewResponse overview = service.getPayrollOverview(
                parsedMonth, parsedDate, role, status, search);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll overview retrieved successfully", overview));
    }

    @GetMapping({"/trainers/{trainerId}/payroll", "/trainers/{trainerId}/payroll/"})
    public ResponseEntity<ApiResponse<TrainerPayrollSummaryResponse>> getTrainerPayrollSummary(
            @PathVariable UUID trainerId,
            @RequestParam(required = false) String month) {
        YearMonth parsedMonth = parseOptionalMonth(month);
        if (parsedMonth == null) {
            parsedMonth = YearMonth.now();
        }
        TrainerPayrollSummaryResponse summary = service.getTrainerPayrollSummary(trainerId, parsedMonth);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll summary retrieved successfully", summary));
    }

    // --- Trainer Payroll Payments ---

    @GetMapping({"/trainers/{trainerId}/payments", "/trainers/{trainerId}/payments/"})
    public ResponseEntity<ApiResponse<List<TrainerPayrollPaymentResponse>>> getTrainerPayments(
            @PathVariable UUID trainerId,
            @RequestParam(required = false) String month) {
        YearMonth parsedMonth = parseOptionalMonth(month);
        List<TrainerPayrollPaymentResponse> payments = service.getTrainerPayments(trainerId, parsedMonth);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll payments retrieved successfully", payments));
    }

    @PostMapping({"/trainers/{trainerId}/payments", "/trainers/{trainerId}/payments/"})
    public ResponseEntity<ApiResponse<TrainerPayrollPaymentResponse>> recordTrainerPayment(
            @PathVariable UUID trainerId,
            @RequestBody TrainerPayrollPaymentRequest request) {
        TrainerPayrollPaymentResponse payment = service.recordTrainerPayment(trainerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Trainer payroll payment recorded successfully", payment));
    }

    @DeleteMapping({"/trainers/{trainerId}/payments/{paymentId}", "/trainers/{trainerId}/payments/{paymentId}/"})
    public ResponseEntity<ApiResponse<Void>> deleteTrainerPayment(
            @PathVariable UUID trainerId,
            @PathVariable UUID paymentId) {
        service.deleteTrainerPayment(trainerId, paymentId);
        return ResponseEntity.ok(ApiResponse.success("Trainer payroll payment deleted successfully", null));
    }

    private LocalDate parseOptionalDate(String raw) {
        if (raw == null || raw.trim().isEmpty() || "ALL".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        return DtoParsingUtils.parseLocalDate(raw);
    }

    private YearMonth parseOptionalMonth(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return YearMonth.parse(raw.trim());
        } catch (Exception ignored) {
            return null;
        }
    }
}

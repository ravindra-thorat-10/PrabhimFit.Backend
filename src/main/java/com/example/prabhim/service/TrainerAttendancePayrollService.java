package com.example.prabhim.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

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

public interface TrainerAttendancePayrollService {

    List<AttendanceResponse> getTrainerAttendance(
            LocalDate date,
            YearMonth month,
            LocalDate startDate,
            LocalDate endDate,
            UUID trainerId,
            String status,
            String search);

    AttendanceResponse upsertTrainerAttendance(TrainerAttendanceUpsertRequest request);

    TrainerDailyAttendanceStatsResponse getTrainerDailyStats(LocalDate date);

    AttendanceResponse updateOvertime(UUID attendanceId, TrainerAttendanceOvertimeRequest request);

    TrainerPayrollConfigResponse getPayrollConfig(UUID trainerId);

    TrainerPayrollConfigResponse savePayrollConfig(UUID trainerId, TrainerPayrollConfigRequest request);

    TrainerPayrollSummaryResponse getTrainerPayrollSummary(UUID trainerId, YearMonth month);

    TrainerPayrollOverviewResponse getPayrollOverview(
            YearMonth month,
            LocalDate date,
            String role,
            String status,
            String search);

    List<TrainerPayrollPaymentResponse> getTrainerPayments(UUID trainerId, YearMonth month);

    TrainerPayrollPaymentResponse recordTrainerPayment(UUID trainerId, TrainerPayrollPaymentRequest request);

    void deleteTrainerPayment(UUID trainerId, UUID paymentId);
}

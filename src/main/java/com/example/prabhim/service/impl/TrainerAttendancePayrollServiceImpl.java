package com.example.prabhim.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.example.prabhim.entity.Attendance;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.TrainerPayrollConfig;
import com.example.prabhim.entity.TrainerPayrollPayment;
import com.example.prabhim.entity.User;
import com.example.prabhim.exception.AttendanceNotFoundException;
import com.example.prabhim.exception.PaymentNotFoundException;
import com.example.prabhim.exception.TrainerNotFoundException;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.TrainerPayrollConfigRepository;
import com.example.prabhim.repository.TrainerPayrollPaymentRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.TrainerAttendancePayrollService;

@Service
@Transactional
public class TrainerAttendancePayrollServiceImpl implements TrainerAttendancePayrollService {

    private final AttendanceRepository attendanceRepository;
    private final TrainerRepository trainerRepository;
    private final TrainerPayrollConfigRepository configRepository;
    private final TrainerPayrollPaymentRepository paymentRepository;
    private final TenantContext tenantContext;

    public TrainerAttendancePayrollServiceImpl(
            AttendanceRepository attendanceRepository,
            TrainerRepository trainerRepository,
            TrainerPayrollConfigRepository configRepository,
            TrainerPayrollPaymentRepository paymentRepository,
            TenantContext tenantContext) {
        this.attendanceRepository = attendanceRepository;
        this.trainerRepository = trainerRepository;
        this.configRepository = configRepository;
        this.paymentRepository = paymentRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getTrainerAttendance(
            LocalDate date,
            YearMonth month,
            LocalDate startDate,
            LocalDate endDate,
            UUID trainerId,
            String status,
            String search) {
        User currentUser = tenantContext.requireCurrentUser();

        if (trainerId != null) {
            findOwnedTrainerOrThrow(trainerId, currentUser);
        }

        LocalDate rangeStart = date;
        LocalDate rangeEnd = date;
        if (rangeStart == null && rangeEnd == null) {
            if (startDate != null || endDate != null) {
                rangeStart = startDate;
                rangeEnd = endDate;
            } else if (month != null) {
                rangeStart = month.atDay(1);
                rangeEnd = month.atEndOfMonth();
            }
        }

        List<Attendance> records;
        if (trainerId != null && rangeStart != null && rangeEnd != null) {
            records = attendanceRepository.findByUserIdAndTrainerIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                    currentUser.getId(), trainerId, rangeStart.atStartOfDay(), rangeEnd.atTime(LocalTime.MAX));
        } else if (rangeStart != null && rangeEnd != null) {
            records = attendanceRepository.findByUserIdAndIsTrainerAttendanceTrueAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                    currentUser.getId(), rangeStart.atStartOfDay(), rangeEnd.atTime(LocalTime.MAX));
        } else {
            records = attendanceRepository.findAll((root, query, cb) -> cb.and(
                    TenantContext.tenantPredicate(cb, root, currentUser),
                    cb.or(
                            cb.isTrue(root.get("isTrainerAttendance")),
                            cb.isNotNull(root.get("trainer"))
                    )
            ));
            records.sort(Comparator.comparing(
                    Attendance::getCheckInTime,
                    Comparator.nullsLast(Comparator.reverseOrder())));
        }

        final String normalizedStatus = AttendanceServiceImpl.normalizeAttendanceStatus(status);
        final String searchTerm = (search != null && !search.trim().isEmpty())
                ? search.trim().toLowerCase(Locale.ROOT)
                : null;
        final LocalDate finalStart = rangeStart;
        final LocalDate finalEnd = rangeEnd;

        List<AttendanceResponse> result = new ArrayList<>();
        for (Attendance a : records) {
            if (trainerId != null && (a.getTrainer() == null || !trainerId.equals(a.getTrainer().getId()))) {
                continue;
            }
            if (finalStart != null && a.getCheckInTime() != null && a.getCheckInTime().toLocalDate().isBefore(finalStart)) {
                continue;
            }
            if (finalEnd != null && a.getCheckInTime() != null && a.getCheckInTime().toLocalDate().isAfter(finalEnd)) {
                continue;
            }
            if (normalizedStatus != null && !"ALL".equals(normalizedStatus)) {
                String recStatus = AttendanceServiceImpl.normalizeAttendanceStatus(a.getStatus());
                if ("IN_GYM".equals(normalizedStatus)) {
                    if (a.getCheckOutTime() != null || AttendanceServiceImpl.isOffDayStatus(recStatus) || "CHECKED_OUT".equals(recStatus)) {
                        continue;
                    }
                } else if ("CHECKED_OUT".equals(normalizedStatus)) {
                    if (a.getCheckOutTime() == null && !"CHECKED_OUT".equals(recStatus)) {
                        continue;
                    }
                } else if (!normalizedStatus.equals(recStatus)) {
                    continue;
                }
            }
            if (searchTerm != null) {
                Trainer t = a.getTrainer();
                String name = t != null && t.getFullName() != null ? t.getFullName().toLowerCase(Locale.ROOT) : "";
                String code = t != null && t.getTrainerCode() != null ? t.getTrainerCode().toLowerCase(Locale.ROOT) : "";
                String phone = t != null && t.getPhone() != null ? t.getPhone().toLowerCase(Locale.ROOT) : "";
                String notes = a.getNotes() != null ? a.getNotes().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(searchTerm) && !code.contains(searchTerm) && !phone.contains(searchTerm) && !notes.contains(searchTerm)) {
                    continue;
                }
            }
            result.add(AttendanceResponse.fromEntity(a));
        }
        return result;
    }

    @Override
    public AttendanceResponse upsertTrainerAttendance(TrainerAttendanceUpsertRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        if (request == null) {
            throw new IllegalArgumentException("Trainer attendance request body is required");
        }

        Trainer trainer = resolveOwnedTrainer(request, currentUser);
        LocalDate targetDate = request.resolveDate();
        String normalizedStatus = AttendanceServiceImpl.normalizeAttendanceStatus(request.getStatus());
        if (normalizedStatus == null || normalizedStatus.isBlank()) {
            normalizedStatus = "PRESENT";
        }
        boolean offDay = AttendanceServiceImpl.isOffDayStatus(normalizedStatus);

        List<Attendance> existing = attendanceRepository
                .findByUserIdAndTrainerIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                        currentUser.getId(), trainer.getId(), targetDate.atStartOfDay(), targetDate.atTime(LocalTime.MAX));

        Attendance record;
        boolean isNew;
        if (!existing.isEmpty()) {
            record = existing.get(0);
            isNew = false;
        } else {
            record = new Attendance();
            record.setUser(currentUser);
            record.setTrainer(trainer);
            record.setIsTrainerAttendance(true);
            record.setMethod("MANUAL");
            record.setFacility(request.getFacility() != null && !request.getFacility().isBlank()
                    ? request.getFacility().trim()
                    : "Downtown Flagship - Studio Turnstiles");
            record.setVerifiedBy(request.getVerifiedBy() != null && !request.getVerifiedBy().isBlank()
                    ? request.getVerifiedBy().trim()
                    : (currentUser.getFullName() != null && !currentUser.getFullName().isBlank() ? currentUser.getFullName() : "Admin"));
            isNew = true;
        }

        record.setStatus(normalizedStatus);
        record.setIsTrainerAttendance(true);
        record.setTrainer(trainer);

        if (offDay) {
            record.setCheckInTime(targetDate.atStartOfDay());
            record.setCheckOutTime(null);
        } else {
            if (request.getCheckInTime() != null && !request.getCheckInTime().trim().isEmpty()) {
                LocalDateTime parsedIn = request.resolveCheckInTime(targetDate);
                if (parsedIn != null) {
                    record.setCheckInTime(parsedIn);
                } else if (isNew || record.getCheckInTime() == null) {
                    record.setCheckInTime(LocalDateTime.of(targetDate, LocalTime.now()));
                }
            } else if (isNew || record.getCheckInTime() == null || record.getCheckInTime().toLocalTime().equals(LocalTime.MIDNIGHT)) {
                record.setCheckInTime(LocalDateTime.of(targetDate, LocalTime.now()));
            }

            if (request.getCheckOutTime() != null) {
                if (request.getCheckOutTime().trim().isEmpty()) {
                    record.setCheckOutTime(null);
                } else {
                    LocalDateTime parsedOut = request.resolveCheckOutTime(targetDate);
                    if (parsedOut != null) {
                        record.setCheckOutTime(parsedOut);
                    }
                }
            }
        }

        if (request.getFacility() != null && !request.getFacility().trim().isEmpty()) {
            record.setFacility(request.getFacility().trim());
        }
        if (request.getVerifiedBy() != null && !request.getVerifiedBy().trim().isEmpty()) {
            record.setVerifiedBy(request.getVerifiedBy().trim());
        }
        if (request.getNotes() != null) {
            record.setNotes(request.getNotes().trim());
        }
        if (request.getOvertimeHours() != null) {
            record.setOvertimeHours(Math.max(0.0, request.getOvertimeHours()));
        }
        if (request.getOvertimePay() != null) {
            record.setOvertimePay(request.getOvertimePay().max(BigDecimal.ZERO));
        }
        if (request.getOvertimeNotes() != null) {
            record.setOvertimeNotes(request.getOvertimeNotes().trim());
        }

        Attendance saved = attendanceRepository.save(record);
        return AttendanceResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerDailyAttendanceStatsResponse getTrainerDailyStats(LocalDate date) {
        User currentUser = tenantContext.requireCurrentUser();
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<Attendance> dailyRecords = attendanceRepository
                .findByUserIdAndIsTrainerAttendanceTrueAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                        currentUser.getId(), targetDate.atStartOfDay(), targetDate.atTime(LocalTime.MAX));
        long totalTrainers = trainerRepository.countByUserId(currentUser.getId());
        return computeDailyStats(targetDate, dailyRecords, totalTrainers);
    }

    @Override
    public AttendanceResponse updateOvertime(UUID attendanceId, TrainerAttendanceOvertimeRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .or(() -> attendanceRepository.findFirstByClientIdAndUserId(attendanceId, currentUser.getId()))
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance record not found with id: " + attendanceId));
        tenantContext.verifyOwnership(attendance.getUser(), attendance.getTenantId(), attendance.getCreatorEmail(),
                currentUser, "attendance record");

        if (request != null) {
            if (request.getOvertimeHours() != null) {
                attendance.setOvertimeHours(Math.max(0.0, request.getOvertimeHours()));
            }
            if (request.getOvertimePay() != null) {
                attendance.setOvertimePay(request.getOvertimePay().max(BigDecimal.ZERO));
            }
            if (request.getOvertimeNotes() != null) {
                attendance.setOvertimeNotes(request.getOvertimeNotes().trim());
            }
        }

        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerPayrollConfigResponse getPayrollConfig(UUID trainerId) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);
        return configRepository.findByUserIdAndTrainerId(currentUser.getId(), trainer.getId())
                .map(TrainerPayrollConfigResponse::fromEntity)
                .orElseGet(() -> TrainerPayrollConfigResponse.defaultForTrainer(
                        trainer, currentUser.getId(), TenantContext.normalizeEmail(currentUser)));
    }

    @Override
    public TrainerPayrollConfigResponse savePayrollConfig(UUID trainerId, TrainerPayrollConfigRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);

        TrainerPayrollConfig config = configRepository.findByUserIdAndTrainerId(currentUser.getId(), trainer.getId())
                .orElseGet(() -> {
                    TrainerPayrollConfig created = new TrainerPayrollConfig();
                    created.setUser(currentUser);
                    created.setTrainer(trainer);
                    created.setSalary(trainer.getMonthlySalary() != null ? trainer.getMonthlySalary().max(BigDecimal.ZERO) : BigDecimal.ZERO);
                    return created;
                });

        if (request != null) {
            if (request.getPayoutType() != null && !request.getPayoutType().trim().isEmpty()) {
                config.setPayoutType(normalizePayoutType(request.getPayoutType()));
            }
            if (request.getSalary() != null) {
                config.setSalary(request.getSalary().max(BigDecimal.ZERO));
            }
            if (request.getSalaryCycle() != null && !request.getSalaryCycle().trim().isEmpty()) {
                config.setSalaryCycle(request.getSalaryCycle().trim());
            }
            if (request.getOpeningBalance() != null) {
                config.setOpeningBalance(request.getOpeningBalance().max(BigDecimal.ZERO));
            }
            if (request.getOpeningBalanceType() != null && !request.getOpeningBalanceType().trim().isEmpty()) {
                String obt = request.getOpeningBalanceType().trim().toUpperCase(Locale.ROOT);
                config.setOpeningBalanceType("ADVANCE".equals(obt) ? "ADVANCE" : "TO_PAY");
            }
            if (request.getLastMonthDue() != null) {
                config.setLastMonthDue(request.getLastMonthDue().max(BigDecimal.ZERO));
            }
        }

        TrainerPayrollConfig saved = configRepository.save(config);
        return TrainerPayrollConfigResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerPayrollSummaryResponse getTrainerPayrollSummary(UUID trainerId, YearMonth month) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);
        YearMonth targetMonth = month != null ? month : YearMonth.now();
        LocalDate start = targetMonth.atDay(1);
        LocalDate end = targetMonth.atEndOfMonth();

        TrainerPayrollConfigResponse cfg = configRepository.findByUserIdAndTrainerId(currentUser.getId(), trainer.getId())
                .map(TrainerPayrollConfigResponse::fromEntity)
                .orElseGet(() -> TrainerPayrollConfigResponse.defaultForTrainer(
                        trainer, currentUser.getId(), TenantContext.normalizeEmail(currentUser)));

        List<Attendance> monthRecords = attendanceRepository
                .findByUserIdAndTrainerIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                        currentUser.getId(), trainer.getId(), start.atStartOfDay(), end.atTime(LocalTime.MAX));
        List<TrainerPayrollPayment> monthPayments = paymentRepository
                .findByUserIdAndTrainerIdAndPaymentDateBetweenOrderByPaymentDateDescCreatedAtDesc(
                        currentUser.getId(), trainer.getId(), start, end);

        LocalDate today = LocalDate.now();
        Attendance todayRecord = monthRecords.stream()
                .filter(a -> a.getCheckInTime() != null && today.equals(a.getCheckInTime().toLocalDate()))
                .findFirst()
                .orElse(null);

        return buildSummary(currentUser, trainer, cfg, targetMonth, monthRecords, monthPayments, todayRecord, true);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerPayrollOverviewResponse getPayrollOverview(
            YearMonth month,
            LocalDate date,
            String role,
            String status,
            String search) {
        User currentUser = tenantContext.requireCurrentUser();
        YearMonth targetMonth = month != null ? month : YearMonth.now();
        LocalDate targetDate = date != null ? date : LocalDate.now();

        LocalDate monthStart = targetMonth.atDay(1);
        LocalDate monthEnd = targetMonth.atEndOfMonth();

        List<Trainer> trainers = trainerRepository.findByUserId(currentUser.getId());
        trainers.sort(Comparator.comparing(
                t -> t.getFullName() != null ? t.getFullName().toLowerCase(Locale.ROOT) : ""));

        Map<UUID, TrainerPayrollConfigResponse> configMap = new HashMap<>();
        for (TrainerPayrollConfig cfg : configRepository.findByUserId(currentUser.getId())) {
            if (cfg.getTrainer() != null) {
                configMap.put(cfg.getTrainer().getId(), TrainerPayrollConfigResponse.fromEntity(cfg));
            }
        }

        List<Attendance> monthAttendance = attendanceRepository
                .findByUserIdAndIsTrainerAttendanceTrueAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                        currentUser.getId(), monthStart.atStartOfDay(), monthEnd.atTime(LocalTime.MAX));
        Map<UUID, List<Attendance>> attendanceByTrainer = new HashMap<>();
        for (Attendance a : monthAttendance) {
            if (a.getTrainer() != null) {
                attendanceByTrainer.computeIfAbsent(a.getTrainer().getId(), k -> new ArrayList<>()).add(a);
            }
        }

        List<Attendance> dailyAttendance;
        if (!targetDate.isBefore(monthStart) && !targetDate.isAfter(monthEnd)) {
            dailyAttendance = monthAttendance.stream()
                    .filter(a -> a.getCheckInTime() != null && targetDate.equals(a.getCheckInTime().toLocalDate()))
                    .toList();
        } else {
            dailyAttendance = attendanceRepository
                    .findByUserIdAndIsTrainerAttendanceTrueAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                            currentUser.getId(), targetDate.atStartOfDay(), targetDate.atTime(LocalTime.MAX));
        }

        // Latest record per trainer for targetDate (results are ordered desc by checkInTime)
        Map<UUID, Attendance> dailyByTrainer = new LinkedHashMap<>();
        for (Attendance a : dailyAttendance) {
            if (a.getTrainer() != null) {
                dailyByTrainer.putIfAbsent(a.getTrainer().getId(), a);
            }
        }

        List<TrainerPayrollPayment> monthPayments = paymentRepository
                .findByUserIdAndPaymentDateBetweenOrderByPaymentDateDescCreatedAtDesc(
                        currentUser.getId(), monthStart, monthEnd);
        Map<UUID, List<TrainerPayrollPayment>> paymentsByTrainer = new HashMap<>();
        for (TrainerPayrollPayment p : monthPayments) {
            if (p.getTrainer() != null) {
                paymentsByTrainer.computeIfAbsent(p.getTrainer().getId(), k -> new ArrayList<>()).add(p);
            }
        }

        String roleFilter = role != null && !role.trim().isEmpty() && !"ALL".equalsIgnoreCase(role.trim())
                ? role.trim().toLowerCase(Locale.ROOT)
                : null;
        String statusFilter = normalizePayrollStatus(status);
        String searchFilter = search != null && !search.trim().isEmpty()
                ? search.trim().toLowerCase(Locale.ROOT)
                : null;

        List<TrainerPayrollSummaryResponse> rows = new ArrayList<>();
        BigDecimal totalLastMonthDue = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;

        String ownerEmail = TenantContext.normalizeEmail(currentUser);
        for (Trainer t : trainers) {
            String spec = t.getSpecialization() != null ? t.getSpecialization().toLowerCase(Locale.ROOT) : "";
            if (roleFilter != null && !spec.contains(roleFilter)) {
                continue;
            }
            if (searchFilter != null) {
                String name = t.getFullName() != null ? t.getFullName().toLowerCase(Locale.ROOT) : "";
                String code = t.getTrainerCode() != null ? t.getTrainerCode().toLowerCase(Locale.ROOT) : "";
                String phone = t.getPhone() != null ? t.getPhone().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(searchFilter) && !code.contains(searchFilter) && !phone.contains(searchFilter) && !spec.contains(searchFilter)) {
                    continue;
                }
            }
            Attendance dateRecord = dailyByTrainer.get(t.getId());
            if (statusFilter != null && !"ALL".equals(statusFilter)) {
                String recPayrollStatus = dateRecord != null ? normalizePayrollStatus(dateRecord.getStatus()) : "";
                if (!statusFilter.equals(recPayrollStatus)) {
                    continue;
                }
            }

            TrainerPayrollConfigResponse cfg = configMap.getOrDefault(
                    t.getId(),
                    TrainerPayrollConfigResponse.defaultForTrainer(t, currentUser.getId(), ownerEmail));

            TrainerPayrollSummaryResponse row = buildSummary(
                    currentUser,
                    t,
                    cfg,
                    targetMonth,
                    attendanceByTrainer.getOrDefault(t.getId(), List.of()),
                    paymentsByTrainer.getOrDefault(t.getId(), List.of()),
                    dateRecord,
                    false);
            rows.add(row);
            totalLastMonthDue = totalLastMonthDue.add(row.getLastMonthDue() != null ? row.getLastMonthDue() : BigDecimal.ZERO);
            totalBalance = totalBalance.add(row.getBalance() != null ? row.getBalance() : BigDecimal.ZERO);
        }

        TrainerPayrollOverviewResponse overview = new TrainerPayrollOverviewResponse();
        overview.setMonth(targetMonth.toString());
        overview.setDate(targetDate);
        overview.setDailyCounts(computeDailyStats(targetDate, dailyAttendance, trainers.size()));
        overview.setRows(rows);
        overview.setTotalLastMonthDue(round2(totalLastMonthDue));
        overview.setTotalBalance(round2(totalBalance));
        return overview;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerPayrollPaymentResponse> getTrainerPayments(UUID trainerId, YearMonth month) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);

        List<TrainerPayrollPayment> payments;
        if (month != null) {
            payments = paymentRepository.findByUserIdAndTrainerIdAndPaymentDateBetweenOrderByPaymentDateDescCreatedAtDesc(
                    currentUser.getId(), trainer.getId(), month.atDay(1), month.atEndOfMonth());
        } else {
            payments = paymentRepository.findByUserIdAndTrainerIdOrderByPaymentDateDescCreatedAtDesc(
                    currentUser.getId(), trainer.getId());
        }
        return payments.stream().map(TrainerPayrollPaymentResponse::fromEntity).toList();
    }

    @Override
    public TrainerPayrollPaymentResponse recordTrainerPayment(UUID trainerId, TrainerPayrollPaymentRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);

        if (request == null || request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        TrainerPayrollPayment payment = new TrainerPayrollPayment();
        payment.setUser(currentUser);
        payment.setTrainer(trainer);
        payment.setTrainerName(trainer.getFullName());
        payment.setType(request.getType() != null && !request.getType().trim().isEmpty()
                ? request.getType().trim()
                : "Salary");
        payment.setPaymentDate(request.resolvePaymentDate());
        payment.setAmount(round2(request.getAmount()));
        payment.setMethod(request.getMethod() != null && !request.getMethod().trim().isEmpty()
                ? request.getMethod().trim()
                : "Cash");
        if (request.getRemarks() != null) {
            payment.setRemarks(request.getRemarks().trim());
        }

        TrainerPayrollPayment saved = paymentRepository.save(payment);
        return TrainerPayrollPaymentResponse.fromEntity(saved);
    }

    @Override
    public void deleteTrainerPayment(UUID trainerId, UUID paymentId) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(trainerId, currentUser);

        TrainerPayrollPayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Trainer payroll payment not found with id: " + paymentId));
        tenantContext.verifyOwnership(payment.getUser(), payment.getTenantId(), payment.getCreatorEmail(),
                currentUser, "trainer payroll payment");
        if (payment.getTrainer() == null || !trainer.getId().equals(payment.getTrainer().getId())) {
            throw new PaymentNotFoundException("Trainer payroll payment not found for this trainer");
        }
        paymentRepository.delete(payment);
    }

    private TrainerPayrollSummaryResponse buildSummary(
            User currentUser,
            Trainer trainer,
            TrainerPayrollConfigResponse cfg,
            YearMonth month,
            List<Attendance> monthRecords,
            List<TrainerPayrollPayment> monthPayments,
            Attendance todayRecord,
            boolean includeLists) {
        int daysInMonth = month.lengthOfMonth();
        BigDecimal salary = cfg.getSalary() != null ? cfg.getSalary().max(BigDecimal.ZERO) : BigDecimal.ZERO;
        String payoutType = normalizePayoutType(cfg.getPayoutType());

        BigDecimal perDayRateRaw;
        if ("Daily".equalsIgnoreCase(payoutType)) {
            perDayRateRaw = salary;
        } else if ("Hourly".equalsIgnoreCase(payoutType)) {
            perDayRateRaw = salary.multiply(BigDecimal.valueOf(8));
        } else {
            perDayRateRaw = daysInMonth > 0
                    ? salary.divide(BigDecimal.valueOf(daysInMonth), 10, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
        }

        int presentDays = 0;
        int absentDays = 0;
        int halfDays = 0;
        int paidLeaveDays = 0;
        int weeklyOffDays = 0;
        double overtimeHours = 0.0;
        BigDecimal overtimePaySum = BigDecimal.ZERO;

        for (Attendance rec : monthRecords) {
            String st = normalizePayrollStatus(rec.getStatus());
            if ("PRESENT".equals(st)) presentDays++;
            else if ("ABSENT".equals(st)) absentDays++;
            else if ("HALF_DAY".equals(st)) halfDays++;
            else if ("PAID_LEAVE".equals(st)) paidLeaveDays++;
            else if ("WEEKLY_OFF".equals(st)) weeklyOffDays++;

            if (rec.getOvertimeHours() != null && rec.getOvertimeHours() > 0) {
                overtimeHours += rec.getOvertimeHours();
            }
            if (rec.getOvertimePay() != null && rec.getOvertimePay().compareTo(BigDecimal.ZERO) > 0) {
                overtimePaySum = overtimePaySum.add(rec.getOvertimePay());
            }
        }

        BigDecimal presentPay = round2(perDayRateRaw.multiply(BigDecimal.valueOf(presentDays)));
        BigDecimal halfDayPay = round2(perDayRateRaw.multiply(BigDecimal.valueOf(halfDays)).multiply(new BigDecimal("0.5")));
        BigDecimal paidLeavePay = round2(perDayRateRaw.multiply(BigDecimal.valueOf(paidLeaveDays)));
        BigDecimal weeklyOffPay = "Daily".equalsIgnoreCase(payoutType)
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : round2(perDayRateRaw.multiply(BigDecimal.valueOf(weeklyOffDays)));
        BigDecimal totalOvertimePay = round2(overtimePaySum);
        BigDecimal totalEarnings = round2(presentPay.add(halfDayPay).add(paidLeavePay).add(weeklyOffPay).add(totalOvertimePay));

        BigDecimal totalPaymentsRaw = BigDecimal.ZERO;
        BigDecimal advanceTotalRaw = BigDecimal.ZERO;
        for (TrainerPayrollPayment tx : monthPayments) {
            BigDecimal amt = tx.getAmount() != null ? tx.getAmount().max(BigDecimal.ZERO) : BigDecimal.ZERO;
            totalPaymentsRaw = totalPaymentsRaw.add(amt);
            if (tx.getType() != null && "advance".equalsIgnoreCase(tx.getType().trim())) {
                advanceTotalRaw = advanceTotalRaw.add(amt);
            }
        }
        BigDecimal totalPayments = round2(totalPaymentsRaw);
        BigDecimal advanceTotal = round2(advanceTotalRaw);

        BigDecimal openingBal = cfg.getOpeningBalance() != null ? cfg.getOpeningBalance().max(BigDecimal.ZERO) : BigDecimal.ZERO;
        BigDecimal openingSigned = "ADVANCE".equalsIgnoreCase(cfg.getOpeningBalanceType())
                ? round2(openingBal.negate())
                : round2(openingBal);
        BigDecimal lastMonthDue = round2(cfg.getLastMonthDue() != null ? cfg.getLastMonthDue().max(BigDecimal.ZERO) : BigDecimal.ZERO);
        BigDecimal balance = round2(openingSigned.add(lastMonthDue).add(totalEarnings).subtract(totalPayments));

        TrainerPayrollSummaryResponse summary = new TrainerPayrollSummaryResponse();
        summary.setUserId(currentUser.getId());
        summary.setTrainerId(trainer.getId());
        summary.setTrainerName(trainer.getFullName());
        summary.setTrainerCode(trainer.getTrainerCode());
        summary.setPhone(trainer.getPhone());
        summary.setRole(trainer.getSpecialization() != null && !trainer.getSpecialization().isBlank()
                ? trainer.getSpecialization()
                : "Trainer");
        summary.setMonth(month.toString());
        summary.setDaysInMonth(daysInMonth);
        summary.setTenantId(TenantContext.normalizeEmail(currentUser));
        summary.setCreatorEmail(TenantContext.normalizeEmail(currentUser));
        summary.setConfig(cfg);
        summary.setPresentDays(presentDays);
        summary.setAbsentDays(absentDays);
        summary.setHalfDays(halfDays);
        summary.setPaidLeaveDays(paidLeaveDays);
        summary.setWeeklyOffDays(weeklyOffDays);
        summary.setOvertimeHours(Math.round(overtimeHours * 100.0) / 100.0);
        summary.setPerDayRate(round2(perDayRateRaw));
        summary.setPresentPay(presentPay);
        summary.setHalfDayPay(halfDayPay);
        summary.setPaidLeavePay(paidLeavePay);
        summary.setWeeklyOffPay(weeklyOffPay);
        summary.setTotalOvertimePay(totalOvertimePay);
        summary.setTotalEarnings(totalEarnings);
        summary.setTotalPayments(totalPayments);
        summary.setAdvanceTotal(advanceTotal);
        summary.setLastMonthDue(lastMonthDue);
        summary.setOpeningSigned(openingSigned);
        summary.setBalance(balance);
        summary.setTodayRecord(todayRecord != null ? AttendanceResponse.fromEntity(todayRecord) : null);

        if (includeLists) {
            summary.setAttendanceRecords(monthRecords.stream().map(AttendanceResponse::fromEntity).toList());
            summary.setPayments(monthPayments.stream().map(TrainerPayrollPaymentResponse::fromEntity).toList());
        } else {
            summary.setAttendanceRecords(List.of());
            summary.setPayments(List.of());
        }
        return summary;
    }

    private TrainerDailyAttendanceStatsResponse computeDailyStats(
            LocalDate date, List<Attendance> dailyRecords, long totalTrainers) {
        Map<UUID, Attendance> latestPerTrainer = new LinkedHashMap<>();
        long orphanPresent = 0, orphanAbsent = 0, orphanHalf = 0, orphanPaid = 0, orphanOff = 0;

        for (Attendance a : dailyRecords) {
            if (a.getTrainer() != null) {
                latestPerTrainer.putIfAbsent(a.getTrainer().getId(), a);
            } else {
                String st = normalizePayrollStatus(a.getStatus());
                if ("PRESENT".equals(st)) orphanPresent++;
                else if ("ABSENT".equals(st)) orphanAbsent++;
                else if ("HALF_DAY".equals(st)) orphanHalf++;
                else if ("PAID_LEAVE".equals(st)) orphanPaid++;
                else if ("WEEKLY_OFF".equals(st)) orphanOff++;
            }
        }

        long present = orphanPresent;
        long absent = orphanAbsent;
        long halfDay = orphanHalf;
        long paidLeave = orphanPaid;
        long weeklyOff = orphanOff;

        for (Attendance a : latestPerTrainer.values()) {
            String st = normalizePayrollStatus(a.getStatus());
            if ("PRESENT".equals(st)) present++;
            else if ("ABSENT".equals(st)) absent++;
            else if ("HALF_DAY".equals(st)) halfDay++;
            else if ("PAID_LEAVE".equals(st)) paidLeave++;
            else if ("WEEKLY_OFF".equals(st)) weeklyOff++;
        }

        return new TrainerDailyAttendanceStatsResponse(date, present, absent, halfDay, paidLeave, weeklyOff, totalTrainers);
    }

    private Trainer findOwnedTrainerOrThrow(UUID trainerId, User currentUser) {
        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new TrainerNotFoundException("Trainer not found with id: " + trainerId));
        tenantContext.verifyOwnership(trainer.getUser(), trainer.getTenantId(), trainer.getCreatorEmail(),
                currentUser, "trainer");
        return trainer;
    }

    private Trainer resolveOwnedTrainer(TrainerAttendanceUpsertRequest request, User currentUser) {
        UUID trainerId = request.resolveTrainerId();
        if (trainerId != null) {
            Trainer trainer = trainerRepository.findById(trainerId)
                    .orElseThrow(() -> new TrainerNotFoundException("Trainer not found with id: " + trainerId));
            if (!tenantContext.isOwnedBy(trainer.getUser(), trainer.getTenantId(), trainer.getCreatorEmail(), currentUser)) {
                throw new AccessDeniedException("Access denied: You do not have permission to access this trainer.");
            }
            return trainer;
        }
        if (request.getTrainerCode() != null && !request.getTrainerCode().trim().isEmpty()) {
            Trainer byCode = trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(
                    currentUser.getId(), request.getTrainerCode().trim()).orElse(null);
            if (byCode != null) {
                return byCode;
            }
        }
        if (request.getTrainerName() != null && !request.getTrainerName().trim().isEmpty()) {
            String cleanName = request.getTrainerName().trim().replaceAll("\\s+", " ");
            List<Trainer> owned = trainerRepository.findByUserId(currentUser.getId());
            Trainer exact = owned.stream()
                    .filter(t -> t.getFullName() != null && t.getFullName().trim().replaceAll("\\s+", " ").equalsIgnoreCase(cleanName))
                    .findFirst()
                    .orElse(null);
            if (exact != null) {
                return exact;
            }
        }
        throw new TrainerNotFoundException("Trainer not found for attendance record");
    }

    private static String normalizePayrollStatus(String raw) {
        String s = AttendanceServiceImpl.normalizeAttendanceStatus(raw);
        if (s == null) {
            return null;
        }
        return switch (s) {
            case "LATE", "CHECKED_OUT" -> "PRESENT";
            default -> s;
        };
    }

    private static String normalizePayoutType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Monthly";
        }
        String clean = raw.trim();
        if ("daily".equalsIgnoreCase(clean)) {
            return "Daily";
        }
        if ("hourly".equalsIgnoreCase(clean)) {
            return "Hourly";
        }
        return "Monthly";
    }

    private static BigDecimal round2(BigDecimal val) {
        if (val == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return val.setScale(2, RoundingMode.HALF_UP);
    }
}

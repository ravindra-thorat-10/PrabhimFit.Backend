package com.example.prabhim.service.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.trainer.TrainerCreateRequest;
import com.example.prabhim.dto.trainer.TrainerResponse;
import com.example.prabhim.dto.trainer.TrainerStatsResponse;
import com.example.prabhim.dto.trainer.TrainerUpdateRequest;
import com.example.prabhim.entity.Attendance;
import com.example.prabhim.entity.DietPlan;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.WorkoutRoutine;
import com.example.prabhim.exception.TrainerAlreadyExistsException;
import com.example.prabhim.exception.TrainerNotFoundException;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.DietPlanRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.repository.UserRepository;
import com.example.prabhim.repository.WorkoutRoutineRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.TrainerService;

@Service
@Transactional
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final DietPlanRepository dietPlanRepository;
    private final WorkoutRoutineRepository workoutRoutineRepository;
    private final AttendanceRepository attendanceRepository;
    private final TenantContext tenantContext;

    @Value("${app.seed-demo-data:false}")
    private boolean seedDemoData;

    public TrainerServiceImpl(
            TrainerRepository trainerRepository,
            MemberRepository memberRepository,
            UserRepository userRepository,
            DietPlanRepository dietPlanRepository,
            WorkoutRoutineRepository workoutRoutineRepository,
            AttendanceRepository attendanceRepository,
            TenantContext tenantContext) {
        this.trainerRepository = trainerRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.dietPlanRepository = dietPlanRepository;
        this.workoutRoutineRepository = workoutRoutineRepository;
        this.attendanceRepository = attendanceRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    public void seedDefaultTrainersIfEmpty() {
        if (!seedDemoData) {
            return;
        }
        User currentUser = tenantContext.getCurrentUser().orElse(null);
        if (currentUser == null) {
            return;
        }
        seedDefaultTrainersForUser(currentUser);
    }

    private void seedDefaultTrainersForUser(User currentUser) {
        if (!seedDemoData || currentUser == null) {
            return;
        }
        if (trainerRepository.countByUserId(currentUser.getId()) == 0) {
            Trainer t1 = new Trainer(
                    "TR-101",
                    "Vikram Malhotra",
                    "vikram@gym.com",
                    "+91 98221 00000",
                    "Strength & Conditioning",
                    "3 Years",
                    new BigDecimal("38000.00"),
                    "Full Time (06:00 - 22:00)",
                    LocalDate.of(2026, 1, 15),
                    "Certified CSCS trainer specializing in powerlifting, hypertrophy, and functional movement.",
                    "ACTIVE"
            );
            t1.setUser(currentUser);

            Trainer t2 = new Trainer(
                    "TR-102",
                    "Priya Sharma",
                    "priya@gym.com",
                    "+91 98222 12345",
                    "HIIT & Functional Training",
                    "4 Years",
                    new BigDecimal("45000.00"),
                    "Morning (06:00 - 14:00)",
                    LocalDate.of(2025, 6, 1),
                    "Former national gymnast with expertise in mobility, calisthenics, and high-intensity metabolic conditioning.",
                    "ACTIVE"
            );
            t2.setUser(currentUser);

            Trainer t3 = new Trainer(
                    "TR-103",
                    "Rohan Joshi",
                    "rohan@gym.com",
                    "+91 98223 44556",
                    "Postural Rehab & Mobility",
                    "5 Years",
                    new BigDecimal("40000.00"),
                    "Evening (14:00 - 22:00)",
                    LocalDate.of(2024, 11, 10),
                    "Kinesiologist focusing on joint health, corrective exercise patterns, and posture optimization.",
                    "ACTIVE"
            );
            t3.setUser(currentUser);

            trainerRepository.saveAllAndFlush(List.of(t1, t2, t3));
        }
    }

    @Override
    public Page<TrainerResponse> getAllTrainers(String search, String status, String specialization, Pageable pageable) {
        return getAllTrainers(search, status, specialization, null, pageable);
    }

    @Override
    public Page<TrainerResponse> getAllTrainers(
            String search, String status, String specialization, String staffType, Pageable pageable) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);

        Pageable effectivePageable = pageable;
        if (pageable == null || pageable.getSort().isUnsorted()) {
            effectivePageable = PageRequest.of(
                    pageable != null ? pageable.getPageNumber() : 0,
                    pageable != null ? pageable.getPageSize() : 10,
                    Sort.by(Sort.Direction.ASC, "trainerCode")
            );
        }

        Page<Trainer> page = trainerRepository.searchTrainersByUserIdAndStaffType(
                currentUser.getId(), search, status, specialization, staffType, effectivePageable);
        return page.map(t -> mapToResponse(t, currentUser.getId()));
    }

    @Override
    public byte[] exportTrainersCsv(String search, String status, String specialization, String staffType) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        UUID userId = currentUser.getId();

        List<Trainer> rows = trainerRepository.findTrainersForExportByUserId(
                userId, search, status, specialization, staffType);

        StringBuilder csv = new StringBuilder();
        csv.append("Trainer ID,Full Name,Category,Email,Phone,Specialization,Experience,Assigned Trainees,Shift,Monthly Salary,Joining Date,Emergency Contact Name,Emergency Contact Phone,Emergency Relationship,Status\n");
        for (Trainer t : rows) {
            long assigned = 0;
            try {
                assigned = memberRepository.countByUserIdAndTrainerId(userId, t.getId());
            } catch (Exception ignored) {
            }
            String category = (t.getStaffType() != null && !t.getStaffType().isBlank())
                    ? t.getStaffType().trim().toUpperCase(Locale.ROOT)
                    : "TRAINER";
            csv.append(escapeCsv(t.getTrainerCode())).append(",")
                    .append(escapeCsv(t.getFullName())).append(",")
                    .append(escapeCsv(category)).append(",")
                    .append(escapeCsv(t.getEmail())).append(",")
                    .append(escapeCsv(t.getPhone())).append(",")
                    .append(escapeCsv(t.getSpecialization())).append(",")
                    .append(escapeCsv(t.getExperience())).append(",")
                    .append(assigned).append(",")
                    .append(escapeCsv(t.getShift())).append(",")
                    .append(t.getMonthlySalary() != null ? t.getMonthlySalary().toPlainString() : "0").append(",")
                    .append(t.getJoiningDate() != null ? t.getJoiningDate().toString() : "").append(",")
                    .append(escapeCsv(t.getEmergencyContactName())).append(",")
                    .append(escapeCsv(t.getEmergencyContactPhone())).append(",")
                    .append(escapeCsv(t.getEmergencyContactRelation())).append(",")
                    .append(escapeCsv(t.getStatus())).append("\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public List<TrainerResponse> getActiveTrainers() {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        List<Trainer> trainers = trainerRepository.findByUserIdAndStatusIgnoreCaseOrderByFullNameAsc(
                currentUser.getId(), "ACTIVE");
        return trainers.stream().map(t -> mapToResponse(t, currentUser.getId())).collect(Collectors.toList());
    }

    @Override
    public TrainerStatsResponse getTrainerStats() {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        UUID userId = currentUser.getId();

        TrainerStatsResponse stats = new TrainerStatsResponse();
        stats.setTotalTrainers(trainerRepository.countByUserId(userId));
        stats.setTrainersCount(trainerRepository.countByUserIdAndStaffType(userId, "TRAINER"));
        stats.setStaffCount(trainerRepository.countByUserIdAndStaffType(userId, "STAFF"));
        long mentored = 0;
        try {
            mentored = memberRepository.countByUserIdAndTrainerIsNotNull(userId);
        } catch (Exception ignored) {
        }
        stats.setTotalTraineesMentored(mentored);
        stats.setActiveTrainers(trainerRepository.countByUserIdAndStatusIgnoreCase(userId, "ACTIVE"));
        stats.setOnLeaveTrainers(trainerRepository.countByUserIdAndStatusIgnoreCase(userId, "ON_LEAVE"));
        stats.setInactiveTrainers(trainerRepository.countByUserIdAndStatusIgnoreCase(userId, "INACTIVE"));

        BigDecimal payroll = trainerRepository.sumActiveMonthlySalaryByUserId(userId);
        if (payroll == null || payroll.compareTo(BigDecimal.ZERO) == 0) {
            payroll = trainerRepository.sumTotalMonthlyPayrollByUserId(userId);
        }
        stats.setTotalMonthlyPayroll(payroll != null ? payroll : BigDecimal.ZERO);

        List<Trainer> userTrainers = trainerRepository.findByUserId(userId);
        Pattern expPattern = Pattern.compile("(\\d+(?:\\.\\d+)?)");
        double expSum = 0.0;
        int expCount = 0;
        Map<String, Integer> specCounts = new HashMap<>();
        Map<String, String> specDisplay = new HashMap<>();

        for (Trainer t : userTrainers) {
            if (t.getExperience() != null && !t.getExperience().isBlank()) {
                Matcher m = expPattern.matcher(t.getExperience());
                if (m.find()) {
                    try {
                        double yrs = Double.parseDouble(m.group(1));
                        if (yrs >= 0) {
                            expSum += yrs;
                            expCount++;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            if (t.getSpecialization() != null && !t.getSpecialization().isBlank()) {
                for (String part : t.getSpecialization().split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) {
                        String key = trimmed.toLowerCase(Locale.ROOT);
                        specCounts.merge(key, 1, Integer::sum);
                        specDisplay.putIfAbsent(key, trimmed);
                    }
                }
            }
        }

        double avgExp = expCount > 0 ? Math.round((expSum / expCount) * 10.0) / 10.0 : 0.0;
        stats.setAverageExperienceYears(avgExp);

        String topSpec = specCounts.entrySet().stream()
                .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry::getKey))
                .map(e -> specDisplay.getOrDefault(e.getKey(), e.getKey()))
                .orElse("");
        stats.setMostPopularSpecialization(topSpec);
        return stats;
    }

    @Override
    public TrainerResponse getTrainerById(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        Trainer trainer = findOwnedTrainerOrThrow(id, currentUser);
        return mapToResponse(trainer, currentUser.getId());
    }

    @Override
    public TrainerResponse getTrainerByCode(String code) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        Trainer trainer = trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(currentUser.getId(), code)
                .orElseThrow(() -> new TrainerNotFoundException("Trainer not found with code: " + code));
        return mapToResponse(trainer, currentUser.getId());
    }

    @Override
    public TrainerResponse createTrainer(TrainerCreateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultTrainersForUser(currentUser);
        String email = request.resolveEmail();
        if (email != null && trainerRepository.existsByUserIdAndEmailIgnoreCase(currentUser.getId(), email)) {
            throw new TrainerAlreadyExistsException("Trainer with email '" + email + "' already exists");
        }

        String requestedCode = request.getTrainerCode() != null ? request.getTrainerCode().trim() : null;
        String code;
        if (requestedCode != null && !requestedCode.isEmpty()) {
            if (trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(currentUser.getId(), requestedCode).isPresent()) {
                throw new TrainerAlreadyExistsException("Trainer with code '" + requestedCode + "' already exists");
            }
            code = requestedCode.toUpperCase(Locale.ROOT);
        } else {
            code = generateNextTrainerCode(currentUser.getId());
        }

        Trainer trainer = new Trainer();
        trainer.setUser(currentUser);
        trainer.setTrainerCode(code);
        trainer.setFullName(request.resolveFullName());
        trainer.setEmail(email != null ? email : (code.toLowerCase() + "@gym.com"));
        trainer.setPhone(request.resolvePhone() != null ? request.resolvePhone() : "+91 00000 00000");
        trainer.setSpecialization(request.getSpecialization());
        trainer.setExperience(request.getExperience() != null ? request.getExperience() : "1 Year");
        trainer.setMonthlySalary(request.getMonthlySalary() != null ? request.getMonthlySalary() : BigDecimal.ZERO);
        trainer.setShift(request.resolveShift());
        trainer.setJoiningDate(request.resolveJoiningDate());
        trainer.setBio(request.resolveBio());
        trainer.setStatus(request.getStatus() != null ? request.getStatus().toUpperCase() : "ACTIVE");
        trainer.setStaffType(request.resolveStaffType());
        trainer.setEmergencyContactName(request.resolveEmergencyContactName());
        trainer.setEmergencyContactPhone(request.resolveEmergencyContactPhone());
        trainer.setEmergencyContactRelation(request.resolveEmergencyContactRelation());
        String resolvedAvatar = request.resolveAvatar();
        trainer.setAvatar(resolvedAvatar != null
                ? resolvedAvatar
                : "https://images.unsplash.com/photo-1568602471122-7832951cc4c5?w=150&auto=format&fit=crop&q=80");

        Trainer saved = trainerRepository.save(trainer);
        return mapToResponse(saved, currentUser.getId());
    }

    @Override
    public TrainerResponse updateTrainer(UUID id, TrainerUpdateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(id, currentUser);

        String newEmail = request.resolveEmail();
        if (newEmail != null && !newEmail.equalsIgnoreCase(trainer.getEmail())) {
            if (trainerRepository.existsByUserIdAndEmailIgnoreCase(currentUser.getId(), newEmail)) {
                throw new TrainerAlreadyExistsException("Trainer with email '" + newEmail + "' already exists");
            }
            trainer.setEmail(newEmail);
        }

        if (request.resolveFullName() != null) {
            trainer.setFullName(request.resolveFullName());
        }

        if (request.resolvePhone() != null) {
            trainer.setPhone(request.resolvePhone());
        }

        if (request.getSpecialization() != null) {
            trainer.setSpecialization(request.getSpecialization());
        }

        if (request.getExperience() != null) {
            trainer.setExperience(request.getExperience());
        }

        if (request.getMonthlySalary() != null) {
            trainer.setMonthlySalary(request.getMonthlySalary());
        }

        if (request.resolveShift() != null) {
            trainer.setShift(request.resolveShift());
        }

        if (request.resolveJoiningDate() != null) {
            trainer.setJoiningDate(request.resolveJoiningDate());
        }

        if (request.resolveBio() != null) {
            trainer.setBio(request.resolveBio());
        }

        String requestedCode = request.getTrainerCode() != null ? request.getTrainerCode().trim() : null;
        if (requestedCode != null && !requestedCode.isEmpty() && !requestedCode.equalsIgnoreCase(trainer.getTrainerCode())) {
            if (trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(currentUser.getId(), requestedCode).isPresent()) {
                throw new TrainerAlreadyExistsException("Trainer with code '" + requestedCode + "' already exists");
            }
            trainer.setTrainerCode(requestedCode.toUpperCase(Locale.ROOT));
        }

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            trainer.setStatus(request.getStatus().trim().toUpperCase());
        }

        String updatedStaffType = request.resolveStaffType();
        if (updatedStaffType != null) {
            trainer.setStaffType(updatedStaffType);
        }

        if (request.getEmergencyContactName() != null) {
            trainer.setEmergencyContactName(request.getEmergencyContactName().trim());
        }

        if (request.getEmergencyContactPhone() != null) {
            trainer.setEmergencyContactPhone(request.getEmergencyContactPhone().trim());
        }

        if (request.getEmergencyContactRelation() != null) {
            trainer.setEmergencyContactRelation(request.getEmergencyContactRelation().trim());
        }

        String updatedAvatar = request.resolveAvatar();
        if (updatedAvatar != null) {
            trainer.setAvatar(updatedAvatar);
        }

        Trainer updated = trainerRepository.save(trainer);
        return mapToResponse(updated, currentUser.getId());
    }

    @Override
    public void deleteTrainer(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        Trainer trainer = findOwnedTrainerOrThrow(id, currentUser);
        // Detach trainer FK references before deleting so linked plans/routines don't trigger constraint failures
        List<DietPlan> linkedDietPlans = dietPlanRepository.findByTrainerIdOrderByCreatedAtDesc(id);
        if (!linkedDietPlans.isEmpty()) {
            linkedDietPlans.forEach(plan -> plan.setTrainer(null));
            dietPlanRepository.saveAll(linkedDietPlans);
        }
        List<WorkoutRoutine> linkedWorkouts = workoutRoutineRepository.findByTrainerIdOrderByCreatedAtDesc(id);
        if (!linkedWorkouts.isEmpty()) {
            linkedWorkouts.forEach(routine -> routine.setTrainer(null));
            workoutRoutineRepository.saveAll(linkedWorkouts);
        }
        List<Attendance> linkedAttendances = attendanceRepository.findByTrainerId(id);
        if (!linkedAttendances.isEmpty()) {
            linkedAttendances.forEach(att -> att.setTrainer(null));
            attendanceRepository.saveAll(linkedAttendances);
        }
        List<Member> linkedMembers = memberRepository.findByAssignedTrainerId(id);
        if (!linkedMembers.isEmpty()) {
            linkedMembers.forEach(m -> m.setAssignedTrainer(null));
            memberRepository.saveAll(linkedMembers);
        }
        trainerRepository.delete(trainer);
    }

    private Trainer findOwnedTrainerOrThrow(UUID id, User currentUser) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new TrainerNotFoundException("Trainer not found with id: " + id));
        tenantContext.verifyOwnership(trainer.getUser(), trainer.getTenantId(), trainer.getCreatorEmail(), currentUser, "trainer");
        return trainer;
    }

    private String generateNextTrainerCode(UUID userId) {
        long count = trainerRepository.countByUserId(userId);
        long nextIndex = 101 + count;
        String candidate = "TR-" + nextIndex;
        while (trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(userId, candidate).isPresent()) {
            nextIndex++;
            candidate = "TR-" + nextIndex;
        }
        return candidate;
    }

    private TrainerResponse mapToResponse(Trainer trainer, UUID userId) {
        long clientCount = 0;
        try {
            clientCount = memberRepository.countByUserIdAndTrainerId(userId, trainer.getId());
        } catch (Exception ignored) {
        }
        return TrainerResponse.fromEntity(trainer, clientCount);
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}

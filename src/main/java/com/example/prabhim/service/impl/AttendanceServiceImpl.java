package com.example.prabhim.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.attendance.AttendanceCheckOutRequest;
import com.example.prabhim.dto.attendance.AttendanceMarkRequest;
import com.example.prabhim.dto.attendance.AttendanceResponse;
import com.example.prabhim.dto.attendance.AttendanceStatsResponse;
import com.example.prabhim.entity.Attendance;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.Gender;
import com.example.prabhim.entity.enums.MemberStatus;
import com.example.prabhim.exception.AttendanceNotFoundException;
import com.example.prabhim.exception.MemberNotFoundException;
import com.example.prabhim.exception.TrainerNotFoundException;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.AttendanceService;

import jakarta.annotation.PostConstruct;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final JdbcTemplate jdbcTemplate;
    private final TenantContext tenantContext;

    @Value("${app.seed-demo-data:false}")
    private boolean seedDemoData;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository,
            TrainerRepository trainerRepository,
            JdbcTemplate jdbcTemplate,
            TenantContext tenantContext) {
        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.tenantContext = tenantContext;
    }

    @PostConstruct
    void initSchema() {
        ensureNullableMemberIdOnPostgres();
    }

    @Override
    public void seedDefaultAttendanceIfEmpty() {
        ensureNullableMemberIdOnPostgres();
        if (!seedDemoData) {
            return;
        }
        User currentUser = tenantContext.getCurrentUser().orElse(null);
        if (currentUser == null) {
            return;
        }
        seedDefaultAttendanceForUser(currentUser);
    }

    private void seedDefaultAttendanceForUser(User currentUser) {
        if (!seedDemoData || currentUser == null) {
            return;
        }
        UUID userId = currentUser.getId();
        if (memberRepository.countByUserId(userId) == 0) {
            seedDefaultMembers(currentUser);
        }

        if (attendanceRepository.countByUserId(userId) == 0) {
            LocalDate today = LocalDate.now();

            Member tanvi = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1008").orElse(null);
            Member rhea = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1006").orElse(null);
            Member ananya = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1004").orElse(null);
            Member kabir = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1003").orElse(null);
            Member neha = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1002").orElse(null);
            Member arjun = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(userId, "FC-1001").orElse(null);

            List<Attendance> records = new ArrayList<>();

            if (tanvi != null) {
                Attendance a1 = new Attendance(
                        tanvi,
                        LocalDateTime.of(today, LocalTime.of(18, 51)),
                        null,
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a1.setUser(currentUser);
                records.add(a1);
            }

            if (rhea != null) {
                Attendance a2 = new Attendance(
                        rhea,
                        LocalDateTime.of(today, LocalTime.of(6, 30)),
                        LocalDateTime.of(today, LocalTime.of(7, 45)),
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a2.setUser(currentUser);
                records.add(a2);
            }

            if (ananya != null) {
                Attendance a3 = new Attendance(
                        ananya,
                        LocalDateTime.of(today, LocalTime.of(6, 30)),
                        LocalDateTime.of(today, LocalTime.of(7, 45)),
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a3.setUser(currentUser);
                records.add(a3);
            }

            if (kabir != null) {
                Attendance a4 = new Attendance(
                        kabir,
                        LocalDateTime.of(today, LocalTime.of(6, 30)),
                        LocalDateTime.of(today, LocalTime.of(7, 45)),
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a4.setUser(currentUser);
                records.add(a4);
            }

            if (neha != null) {
                Attendance a5 = new Attendance(
                        neha,
                        LocalDateTime.of(today, LocalTime.of(6, 30)),
                        LocalDateTime.of(today, LocalTime.of(7, 45)),
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a5.setUser(currentUser);
                records.add(a5);
            }

            if (arjun != null) {
                Attendance a6 = new Attendance(
                        arjun,
                        LocalDateTime.of(today, LocalTime.of(6, 0)),
                        LocalDateTime.of(today, LocalTime.of(7, 15)),
                        "PRESENT",
                        "Marcus Vance",
                        "Downtown Flagship - Studio Turnstiles"
                );
                a6.setUser(currentUser);
                records.add(a6);
            }

            if (!records.isEmpty()) {
                attendanceRepository.saveAllAndFlush(records);
            }
        }
    }

    private void seedDefaultMembers(User currentUser) {
        List<Member> list = new ArrayList<>();
        list.add(createMemberSeed(currentUser, "Arjun", "Kapoor", "arjun@example.com", "+91 98221 00101", Gender.MALE, "FC-1001"));
        list.add(createMemberSeed(currentUser, "Neha", "Kulkarni", "neha@example.com", "+91 98221 00102", Gender.FEMALE, "FC-1002"));
        list.add(createMemberSeed(currentUser, "Kabir", "Singhania", "kabir.s@example.com", "+91 98221 00103", Gender.MALE, "FC-1003"));
        list.add(createMemberSeed(currentUser, "Ananya", "Deshmukh", "ananya@example.com", "+91 98221 00104", Gender.FEMALE, "FC-1004"));
        list.add(createMemberSeed(currentUser, "Meera", "Patel", "meera@example.com", "+91 98221 00105", Gender.FEMALE, "FC-1005"));
        list.add(createMemberSeed(currentUser, "Rhea", "Sen", "rhea@example.com", "+91 98221 00106", Gender.FEMALE, "FC-1006"));
        list.add(createMemberSeed(currentUser, "Dev", "Nair", "dev@example.com", "+91 98221 00107", Gender.MALE, "FC-1007"));
        list.add(createMemberSeed(currentUser, "Tanvi", "Agarwal", "tanvi@example.com", "+91 98221 00108", Gender.FEMALE, "FC-1008"));
        list.add(createMemberSeed(currentUser, "Zoya", "Akhtar", "zoya@example.com", "+91 98221 00109", Gender.FEMALE, "FC-1009"));
        memberRepository.saveAllAndFlush(list);
    }

    private Member createMemberSeed(User currentUser, String first, String last, String email, String phone, Gender gender, String code) {
        Member m = new Member();
        m.setUser(currentUser);
        m.setFirstName(first);
        m.setLastName(last);
        m.setEmail(email);
        m.setPhone(phone);
        m.setGender(gender);
        m.setMemberCode(code);
        m.setStatus(MemberStatus.ACTIVE);
        m.setJoinDate(LocalDate.of(2026, 1, 10));
        return m;
    }

    @Override
    public Page<AttendanceResponse> getAttendance(String search, LocalDate date, String status, Pageable pageable) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        LocalDate targetDate = date != null ? date : LocalDate.now();
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        Pageable effectivePageable = pageable != null ? pageable : PageRequest.of(0, 20);
        Page<Attendance> page = attendanceRepository.findByFiltersAndUserId(
                currentUser.getId(), startOfDay, endOfDay, search, status, effectivePageable);
        return page.map(AttendanceResponse::fromEntity);
    }

    @Override
    public AttendanceStatsResponse getAttendanceStats(LocalDate date) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        LocalDate targetDate = date != null ? date : LocalDate.now();
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        AttendanceStatsResponse stats = new AttendanceStatsResponse();
        stats.setOnTimeCheckInsToday(attendanceRepository.countOnTimeCheckInsBetweenByUserId(
                currentUser.getId(), startOfDay, endOfDay));
        stats.setLateArrivalsToday(attendanceRepository.countLateArrivalsBetweenByUserId(
                currentUser.getId(), startOfDay, endOfDay));
        stats.setTotalRegisteredAthletes(memberRepository.countByUserId(currentUser.getId()));
        stats.setSelectedDate(targetDate);
        return stats;
    }

    @Override
    public AttendanceResponse markAttendance(AttendanceMarkRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        boolean trainerMode = Boolean.TRUE.equals(request.getIsTrainerAttendance())
                || request.resolveTrainerId() != null
                || (request.getTrainerCode() != null && !request.getTrainerCode().trim().isEmpty())
                || (request.getTrainerName() != null && !request.getTrainerName().trim().isEmpty());

        Member member = null;
        Trainer trainer = null;

        if (trainerMode) {
            trainer = resolveTrainerForAttendance(request, currentUser);
            if (trainer == null) {
                throw new TrainerNotFoundException("Trainer not found for attendance record");
            }
        } else {
            UUID memberId = request.resolveMemberId();
            if (memberId != null) {
                member = memberRepository.findById(memberId)
                        .filter(m -> tenantContext.isOwnedBy(m.getUser(), m.getTenantId(), m.getCreatorEmail(), currentUser))
                        .orElse(null);
            }
            if (member == null && request.getMemberCode() != null && !request.getMemberCode().trim().isEmpty()) {
                String code = request.getMemberCode().trim();
                member = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(currentUser.getId(), code).orElse(null);
            }
            if (member == null && request.getMemberName() != null && !request.getMemberName().trim().isEmpty()) {
                String name = request.getMemberName().trim().replaceAll("\\s+", " ");
                List<Member> allMembers = memberRepository.findByUserId(currentUser.getId());
                member = allMembers.stream()
                        .filter(m -> (((m.getFirstName() != null ? m.getFirstName() : "") + " "
                                + (m.getLastName() != null ? m.getLastName() : "")).trim().replaceAll("\\s+", " "))
                                .equalsIgnoreCase(name))
                        .findFirst()
                        .orElse(null);
                if (member == null) {
                    List<Member> firstNameMatches = allMembers.stream()
                            .filter(m -> m.getFirstName() != null && m.getFirstName().trim().equalsIgnoreCase(name))
                            .toList();
                    if (firstNameMatches.size() == 1) {
                        member = firstNameMatches.get(0);
                    }
                }
            }

            if (member == null) {
                throw new MemberNotFoundException("Member not found for attendance record");
            }
        }

        LocalDate date = request.resolveSessionDate();
        LocalDateTime checkIn = request.resolveCheckInTime(date);
        LocalDateTime checkOut = request.resolveCheckOutTime(date);

        Attendance attendance = new Attendance();
        attendance.setUser(currentUser);
        attendance.setClientId(request.getId());
        attendance.setMember(member);
        attendance.setTrainer(trainer);
        attendance.setIsTrainerAttendance(trainerMode);
        attendance.setCheckInTime(checkIn);
        attendance.setCheckOutTime(checkOut);
        attendance.setStatus(request.getStatus() != null ? request.getStatus().toUpperCase() : "PRESENT");
        attendance.setFacility(request.getFacility() != null ? request.getFacility() : "Downtown Flagship - Studio Turnstiles");
        attendance.setVerifiedBy(request.getVerifiedBy() != null ? request.getVerifiedBy() : "Marcus Vance");
        attendance.setMethod("MANUAL");
        if (request.getNotes() != null) {
            attendance.setNotes(request.getNotes().trim());
        }

        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.fromEntity(saved);
    }

    @Override
    public AttendanceResponse getAttendanceById(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);
        Attendance attendance = findAttendanceRecordOrThrow(id, currentUser);
        return AttendanceResponse.fromEntity(attendance);
    }

    @Override
    public AttendanceResponse updateAttendance(UUID id, AttendanceMarkRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);
        Attendance attendance = findAttendanceRecordOrThrow(id, currentUser);

        if (request != null) {
            LocalDate date = request.getSessionDate() != null ? request.resolveSessionDate() : attendance.getCheckInTime().toLocalDate();

            if (request.getCheckInTime() != null && !request.getCheckInTime().trim().isEmpty()) {
                attendance.setCheckInTime(request.resolveCheckInTime(date));
            }
            if (request.getCheckOutTime() != null && !request.getCheckOutTime().trim().isEmpty()) {
                attendance.setCheckOutTime(request.resolveCheckOutTime(date));
            }
            if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
                attendance.setStatus(request.getStatus().trim().toUpperCase());
            }
            if (request.getFacility() != null && !request.getFacility().trim().isEmpty()) {
                attendance.setFacility(request.getFacility().trim());
            }
            if (request.getVerifiedBy() != null && !request.getVerifiedBy().trim().isEmpty()) {
                attendance.setVerifiedBy(request.getVerifiedBy().trim());
            }
            if (request.getNotes() != null) {
                attendance.setNotes(request.getNotes().trim());
            }
        }

        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.fromEntity(saved);
    }

    @Override
    public void deleteAttendance(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        Attendance attendance = findAttendanceRecordOrThrow(id, currentUser);
        attendanceRepository.delete(attendance);
    }

    @Override
    public AttendanceResponse checkOut(UUID id, AttendanceCheckOutRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        Attendance attendance = findAttendanceRecordOrThrow(id, currentUser);

        LocalDateTime checkOutTime = LocalDateTime.now();
        if (request != null && request.getCheckOutDateTime() != null) {
            checkOutTime = request.getCheckOutDateTime();
        } else if (request != null && request.getCheckOutTime() != null && !request.getCheckOutTime().trim().isEmpty()) {
            try {
                String str = request.getCheckOutTime().trim();
                LocalTime lt;
                if (str.toUpperCase().contains("AM") || str.toUpperCase().contains("PM")) {
                    lt = LocalTime.parse(str.toUpperCase(), DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
                } else {
                    lt = LocalTime.parse(str, DateTimeFormatter.ofPattern("HH:mm"));
                }
                checkOutTime = LocalDateTime.of(attendance.getCheckInTime().toLocalDate(), lt);
            } catch (Exception ignored) {
            }
        }

        attendance.setCheckOutTime(checkOutTime);
        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.fromEntity(saved);
    }

    @Override
    public byte[] exportAttendanceCsv(LocalDate date) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        LocalDate targetDate = date != null ? date : LocalDate.now();
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        List<Attendance> records = attendanceRepository.findAllForExportByUserId(
                currentUser.getId(), startOfDay, endOfDay);

        StringBuilder csv = new StringBuilder();
        csv.append("Attendance ID,Member Code,Member Name,Phone,Check-In Time,Check-Out Time,Status,Verified By,Facility\n");

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a", Locale.ENGLISH);

        for (Attendance a : records) {
            String memCode = a.getMember() != null
                    ? a.getMember().getMemberCode()
                    : (a.getTrainer() != null ? a.getTrainer().getTrainerCode() : "");
            String memName = a.getMember() != null
                    ? ((a.getMember().getFirstName() != null ? a.getMember().getFirstName() : "") + " "
                            + (a.getMember().getLastName() != null ? a.getMember().getLastName() : "")).trim()
                    : (a.getTrainer() != null ? a.getTrainer().getFullName() : "");
            String phone = a.getMember() != null
                    ? a.getMember().getPhone()
                    : (a.getTrainer() != null ? a.getTrainer().getPhone() : "");
            String inTime = a.getCheckInTime() != null ? a.getCheckInTime().format(dtf) : "";
            String outTime = a.getCheckOutTime() != null ? a.getCheckOutTime().format(dtf) : "ACTIVE SESSION";
            String status = a.getStatus();
            String verified = a.getVerifiedBy() != null ? a.getVerifiedBy() : "";
            String facility = a.getFacility() != null ? a.getFacility() : "";

            csv.append(escapeCsv(a.getId().toString())).append(",")
                    .append(escapeCsv(memCode)).append(",")
                    .append(escapeCsv(memName)).append(",")
                    .append(escapeCsv(phone)).append(",")
                    .append(escapeCsv(inTime)).append(",")
                    .append(escapeCsv(outTime)).append(",")
                    .append(escapeCsv(status)).append(",")
                    .append(escapeCsv(verified)).append(",")
                    .append(escapeCsv(facility)).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private Attendance findAttendanceRecordOrThrow(UUID id, User currentUser) {
        Attendance attendance = attendanceRepository.findById(id)
                .or(() -> attendanceRepository.findFirstByClientIdAndUserId(id, currentUser.getId()))
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance record not found with id: " + id));
        tenantContext.verifyOwnership(attendance.getUser(), attendance.getTenantId(), attendance.getCreatorEmail(), currentUser, "attendance record");
        return attendance;
    }

    private Trainer resolveTrainerForAttendance(AttendanceMarkRequest request, User currentUser) {
        UUID trainerId = request.resolveTrainerId();
        if (trainerId != null) {
            Trainer byId = trainerRepository.findById(trainerId)
                    .filter(t -> tenantContext.isOwnedBy(t.getUser(), t.getTenantId(), t.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (byId != null) {
                return byId;
            }
        }
        if (request.getTrainerCode() != null && !request.getTrainerCode().trim().isEmpty()) {
            String code = request.getTrainerCode().trim();
            Trainer byCode = trainerRepository.findFirstByUserIdAndTrainerCodeIgnoreCase(currentUser.getId(), code).orElse(null);
            if (byCode != null) {
                return byCode;
            }
        }
        String candidateName = request.getTrainerName() != null && !request.getTrainerName().trim().isEmpty()
                ? request.getTrainerName()
                : request.getMemberName();
        if (candidateName != null && !candidateName.trim().isEmpty()) {
            String cleanName = candidateName.trim().replaceAll("\\s+", " ");
            List<Trainer> allTrainers = trainerRepository.findByUserId(currentUser.getId());
            Trainer exact = allTrainers.stream()
                    .filter(t -> t.getFullName() != null && t.getFullName().trim().replaceAll("\\s+", " ").equalsIgnoreCase(cleanName))
                    .findFirst()
                    .orElse(null);
            if (exact != null) {
                return exact;
            }
            List<Trainer> firstMatches = allTrainers.stream()
                    .filter(t -> t.getFirstName() != null && t.getFirstName().trim().equalsIgnoreCase(cleanName))
                    .toList();
            if (firstMatches.size() == 1) {
                return firstMatches.get(0);
            }
        }
        return null;
    }

    private void ensureNullableMemberIdOnPostgres() {
        try (var conn = jdbcTemplate.getDataSource() != null ? jdbcTemplate.getDataSource().getConnection() : null) {
            if (conn != null && "PostgreSQL".equalsIgnoreCase(conn.getMetaData().getDatabaseProductName())) {
                jdbcTemplate.execute("ALTER TABLE attendance ALTER COLUMN member_id DROP NOT NULL");
            }
        } catch (Exception ignored) {
        }
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}

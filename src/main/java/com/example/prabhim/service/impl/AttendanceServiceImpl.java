package com.example.prabhim.service.impl;

import java.math.BigDecimal;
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
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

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
        return getAttendance(search, date, null, null, status, null, null, null, null, pageable);
    }

    @Override
    public Page<AttendanceResponse> getAttendance(
            String search,
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            String status,
            String role,
            Boolean isTrainerAttendance,
            UUID memberId,
            UUID trainerId,
            Pageable pageable) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        LocalDate rangeStart = date != null ? date : startDate;
        LocalDate rangeEnd = date != null ? date : endDate;
        LocalDateTime startDt = rangeStart != null ? rangeStart.atStartOfDay() : null;
        LocalDateTime endDt = rangeEnd != null ? rangeEnd.atTime(LocalTime.MAX) : null;

        String normalizedRole = role != null ? role.trim().toUpperCase(Locale.ROOT) : "";
        Boolean effectiveTrainerFilter = isTrainerAttendance;
        if (effectiveTrainerFilter == null) {
            if ("TRAINER".equals(normalizedRole) || "TRAINERS".equals(normalizedRole)) {
                effectiveTrainerFilter = Boolean.TRUE;
            } else if ("MEMBER".equals(normalizedRole) || "MEMBERS".equals(normalizedRole)) {
                effectiveTrainerFilter = Boolean.FALSE;
            }
        }
        final Boolean trainerFlag = effectiveTrainerFilter;
        final String normalizedStatus = normalizeAttendanceStatus(status);
        final String searchTerm = (search != null && !search.trim().isEmpty())
                ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%"
                : null;

        Specification<Attendance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(TenantContext.tenantPredicate(cb, root, currentUser));

            if (startDt != null && endDt != null) {
                predicates.add(cb.between(root.get("checkInTime"), startDt, endDt));
            } else if (startDt != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("checkInTime"), startDt));
            } else if (endDt != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("checkInTime"), endDt));
            }

            if (Boolean.TRUE.equals(trainerFlag)) {
                predicates.add(cb.or(
                        cb.isTrue(root.get("isTrainerAttendance")),
                        cb.isNotNull(root.get("trainer"))
                ));
            } else if (Boolean.FALSE.equals(trainerFlag)) {
                predicates.add(cb.and(
                        cb.or(cb.isNull(root.get("isTrainerAttendance")), cb.isFalse(root.get("isTrainerAttendance"))),
                        cb.isNull(root.get("trainer"))
                ));
            }

            if (memberId != null) {
                predicates.add(cb.equal(root.get("member").get("id"), memberId));
            }
            if (trainerId != null) {
                predicates.add(cb.equal(root.get("trainer").get("id"), trainerId));
            }

            if (normalizedStatus != null && !"ALL".equals(normalizedStatus)) {
                if ("IN_GYM".equals(normalizedStatus)) {
                    predicates.add(cb.isNull(root.get("checkOutTime")));
                    predicates.add(cb.not(cb.upper(cb.coalesce(root.get("status"), "PRESENT"))
                            .in("CHECKED_OUT", "ABSENT", "PAID_LEAVE", "WEEKLY_OFF")));
                } else if ("CHECKED_OUT".equals(normalizedStatus)) {
                    predicates.add(cb.or(
                            cb.isNotNull(root.get("checkOutTime")),
                            cb.equal(cb.upper(cb.coalesce(root.get("status"), "")), "CHECKED_OUT")
                    ));
                } else {
                    predicates.add(cb.equal(cb.upper(cb.coalesce(root.get("status"), "PRESENT")), normalizedStatus));
                }
            }

            if (searchTerm != null) {
                Join<Attendance, Member> mJoin = root.join("member", JoinType.LEFT);
                Join<Attendance, Trainer> tJoin = root.join("trainer", JoinType.LEFT);
                Predicate memberMatch = cb.and(
                        cb.isNotNull(mJoin.get("id")),
                        cb.or(
                                cb.like(cb.lower(cb.concat(cb.concat(cb.coalesce(mJoin.get("firstName"), ""), " "),
                                        cb.coalesce(mJoin.get("lastName"), ""))), searchTerm),
                                cb.like(cb.lower(cb.coalesce(mJoin.get("memberCode"), "")), searchTerm),
                                cb.like(cb.coalesce(mJoin.get("phone"), ""), searchTerm)
                        )
                );
                Predicate trainerMatch = cb.and(
                        cb.isNotNull(tJoin.get("id")),
                        cb.or(
                                cb.like(cb.lower(cb.coalesce(tJoin.get("fullName"), "")), searchTerm),
                                cb.like(cb.lower(cb.coalesce(tJoin.get("trainerCode"), "")), searchTerm),
                                cb.like(cb.coalesce(tJoin.get("phone"), ""), searchTerm)
                        )
                );
                Predicate notesMatch = cb.like(cb.lower(cb.coalesce(root.get("notes"), "")), searchTerm);
                predicates.add(cb.or(memberMatch, trainerMatch, notesMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable effectivePageable = pageable != null
                ? (pageable.getSort().isSorted()
                    ? pageable
                    : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "checkInTime")))
                : PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "checkInTime"));

        Page<Attendance> page = attendanceRepository.findAll(spec, effectivePageable);
        return page.map(AttendanceResponse::fromEntity);
    }

    @Override
    public AttendanceStatsResponse getAttendanceStats(LocalDate date) {
        return getAttendanceStats(date, null, null, null);
    }

    @Override
    public AttendanceStatsResponse getAttendanceStats(LocalDate date, LocalDate startDate, LocalDate endDate, String role) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultAttendanceForUser(currentUser);

        LocalDate rangeStart = date != null ? date : startDate;
        LocalDate rangeEnd = date != null ? date : endDate;
        if (rangeStart == null && rangeEnd == null) {
            rangeStart = LocalDate.now();
            rangeEnd = LocalDate.now();
        }
        LocalDateTime startDt = rangeStart != null ? rangeStart.atStartOfDay() : null;
        LocalDateTime endDt = rangeEnd != null ? rangeEnd.atTime(LocalTime.MAX) : null;

        String normalizedRole = role != null ? role.trim().toUpperCase(Locale.ROOT) : "";
        boolean onlyTrainers = "TRAINER".equals(normalizedRole) || "TRAINERS".equals(normalizedRole);
        boolean onlyMembers = "MEMBER".equals(normalizedRole) || "MEMBERS".equals(normalizedRole);

        List<Attendance> rows = (startDt != null && endDt != null)
                ? attendanceRepository.findByUserIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(currentUser.getId(), startDt, endDt)
                : attendanceRepository.findAll((root, q, cb) -> TenantContext.tenantPredicate(cb, root, currentUser));

        long onTime = 0;
        long late = 0;
        long inGym = 0;
        long checkedOut = 0;
        long absent = 0;
        long halfDay = 0;
        long paidLeave = 0;
        long weeklyOff = 0;
        long total = 0;

        for (Attendance a : rows) {
            boolean isTrainerRec = Boolean.TRUE.equals(a.getIsTrainerAttendance()) || a.getTrainer() != null;
            if (onlyTrainers && !isTrainerRec) continue;
            if (onlyMembers && isTrainerRec) continue;

            total++;
            String st = normalizeAttendanceStatus(a.getStatus());
            if ("PRESENT".equals(st)) onTime++;
            else if ("LATE".equals(st)) late++;
            else if ("ABSENT".equals(st)) absent++;
            else if ("HALF_DAY".equals(st)) halfDay++;
            else if ("PAID_LEAVE".equals(st)) paidLeave++;
            else if ("WEEKLY_OFF".equals(st)) weeklyOff++;

            boolean hasCheckedOut = a.getCheckOutTime() != null || "CHECKED_OUT".equals(st);
            boolean isOffDay = "ABSENT".equals(st) || "PAID_LEAVE".equals(st) || "WEEKLY_OFF".equals(st);
            if (hasCheckedOut) {
                checkedOut++;
            } else if (!isOffDay) {
                inGym++;
            }
        }

        AttendanceStatsResponse stats = new AttendanceStatsResponse();
        stats.setOnTimeCheckInsToday(onTime);
        stats.setLateArrivalsToday(late);
        stats.setCurrentlyInGym(inGym);
        stats.setCheckedOutCount(checkedOut);
        stats.setAbsentCount(absent);
        stats.setHalfDayCount(halfDay);
        stats.setPaidLeaveCount(paidLeave);
        stats.setWeeklyOffCount(weeklyOff);
        stats.setTotalRecords(total);
        stats.setTotalRegisteredAthletes(memberRepository.countByUserId(currentUser.getId()));
        stats.setSelectedDate(date != null ? date : (rangeStart != null && rangeStart.equals(rangeEnd) ? rangeStart : null));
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
        String normalizedStatus = normalizeAttendanceStatus(request.getStatus());
        if (normalizedStatus == null || normalizedStatus.isEmpty()) {
            normalizedStatus = "PRESENT";
        }
        boolean isOffDay = isOffDayStatus(normalizedStatus);
        LocalDateTime checkIn = isOffDay && (request.getCheckInTime() == null || request.getCheckInTime().trim().isEmpty())
                ? date.atStartOfDay()
                : request.resolveCheckInTime(date);
        if (checkIn == null) {
            checkIn = isOffDay ? date.atStartOfDay() : LocalDateTime.of(date, LocalTime.now());
        }
        LocalDateTime checkOut = isOffDay ? null : request.resolveCheckOutTime(date);

        Attendance attendance = new Attendance();
        attendance.setUser(currentUser);
        attendance.setClientId(request.getId());
        attendance.setMember(member);
        attendance.setTrainer(trainer);
        attendance.setIsTrainerAttendance(trainerMode);
        attendance.setCheckInTime(checkIn);
        attendance.setCheckOutTime(checkOut);
        attendance.setStatus(normalizedStatus);
        attendance.setFacility(request.getFacility() != null ? request.getFacility() : "Downtown Flagship - Studio Turnstiles");
        attendance.setVerifiedBy(request.getVerifiedBy() != null ? request.getVerifiedBy() : "Marcus Vance");
        attendance.setMethod("MANUAL");
        if (request.getNotes() != null) {
            attendance.setNotes(request.getNotes().trim());
        }
        if (request.getOvertimeHours() != null) {
            attendance.setOvertimeHours(Math.max(0.0, request.getOvertimeHours()));
        }
        if (request.getOvertimePay() != null) {
            attendance.setOvertimePay(request.getOvertimePay().max(BigDecimal.ZERO));
        }
        if (request.getOvertimeNotes() != null) {
            attendance.setOvertimeNotes(request.getOvertimeNotes().trim());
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
            LocalDate date = request.getSessionDate() != null
                    ? request.resolveSessionDate()
                    : (attendance.getCheckInTime() != null ? attendance.getCheckInTime().toLocalDate() : LocalDate.now());

            String updatedStatus = null;
            if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
                updatedStatus = normalizeAttendanceStatus(request.getStatus());
                attendance.setStatus(updatedStatus);
            }

            if (isOffDayStatus(updatedStatus)) {
                attendance.setCheckInTime(date.atStartOfDay());
                attendance.setCheckOutTime(null);
            } else {
                if (request.getCheckInTime() != null) {
                    if (!request.getCheckInTime().trim().isEmpty()) {
                        LocalDateTime parsedIn = request.resolveCheckInTime(date);
                        if (parsedIn != null) {
                            attendance.setCheckInTime(parsedIn);
                        }
                    }
                }
                if (request.getCheckOutTime() != null) {
                    if (request.getCheckOutTime().trim().isEmpty()) {
                        attendance.setCheckOutTime(null);
                    } else {
                        attendance.setCheckOutTime(request.resolveCheckOutTime(date));
                    }
                }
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
        if (request != null && request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            attendance.setStatus(normalizeAttendanceStatus(request.getStatus()));
        }
        if (request != null && request.getNotes() != null) {
            attendance.setNotes(request.getNotes().trim());
        }
        Attendance saved = attendanceRepository.save(attendance);
        return AttendanceResponse.fromEntity(saved);
    }

    public static String normalizeAttendanceStatus(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s-]+", "_");
        if (s.isEmpty()) {
            return null;
        }
        return switch (s) {
            case "P" -> "PRESENT";
            case "A" -> "ABSENT";
            case "HD", "HALF" -> "HALF_DAY";
            case "PL", "LEAVE" -> "PAID_LEAVE";
            case "WO", "WEEKOFF" -> "WEEKLY_OFF";
            case "CHECKEDOUT", "OUT" -> "CHECKED_OUT";
            default -> s;
        };
    }

    public static boolean isOffDayStatus(String normalizedStatus) {
        return "ABSENT".equals(normalizedStatus)
                || "PAID_LEAVE".equals(normalizedStatus)
                || "WEEKLY_OFF".equals(normalizedStatus);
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

package com.example.prabhim.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.prabhim.dto.LoginRequest;
import com.example.prabhim.dto.RegisterRequest;
import com.example.prabhim.entity.Attendance;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.Gender;
import com.example.prabhim.entity.enums.MemberStatus;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.MemberActivityLogRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.MembershipPlanRepository;
import com.example.prabhim.repository.MembershipRepository;
import com.example.prabhim.repository.PaymentRepository;
import com.example.prabhim.repository.SessionRepository;
import com.example.prabhim.repository.TrainerPayrollConfigRepository;
import com.example.prabhim.repository.TrainerPayrollPaymentRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
class TrainerAttendancePayrollControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MemberActivityLogRepository memberActivityLogRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainerPayrollConfigRepository payrollConfigRepository;

    @Autowired
    private TrainerPayrollPaymentRepository payrollPaymentRepository;

    private User ownerA;
    private User ownerB;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        payrollPaymentRepository.deleteAll();
        payrollConfigRepository.deleteAll();
        attendanceRepository.deleteAll();
        membershipRepository.deleteAll();
        paymentRepository.deleteAll();
        memberActivityLogRepository.deleteAll();
        memberRepository.deleteAll();
        membershipPlanRepository.deleteAll();
        trainerRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        tokenA = registerAndLogin("owner.a@prabhim.com", "OwnerA@12345", "Arti", "Lande");
        ownerA = userRepository.findByEmail("owner.a@prabhim.com").orElseThrow();

        tokenB = registerAndLogin("owner.b@prabhim.com", "OwnerB@12345", "Rohan", "Verma");
        ownerB = userRepository.findByEmail("owner.b@prabhim.com").orElseThrow();
    }

    private String registerAndLogin(String email, String password, String first, String last) throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setEmail(email);
        reg.setPassword(password);
        reg.setPasswordConfirm(password);
        reg.setFirstName(first);
        reg.setLastName(last);

        mockMvc.perform(post("/api/v1/auth/register/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setEmailVerified(true);
        user.setStaff(true);
        userRepository.save(user);

        LoginRequest login = new LoginRequest();
        login.setEmail(email);
        login.setPassword(password);

        MvcResult res = mockMvc.perform(post("/api/v1/auth/login/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("access").asText();
    }

    private Trainer createTrainer(User owner, String code, String name, String spec, String phone, String salary) {
        Trainer t = new Trainer();
        t.setUser(owner);
        t.setTrainerCode(code);
        t.setFullName(name);
        t.setEmail(code.toLowerCase() + "@prabhim.com");
        t.setPhone(phone);
        t.setSpecialization(spec);
        t.setMonthlySalary(new BigDecimal(salary));
        t.setStatus("ACTIVE");
        return trainerRepository.save(t);
    }

    private Member createMember(User owner, String code, String first, String last, String phone) {
        Member m = new Member();
        m.setUser(owner);
        m.setMemberCode(code);
        m.setFirstName(first);
        m.setLastName(last);
        m.setEmail(code.toLowerCase() + "@prabhim.com");
        m.setPhone(phone);
        m.setGender(Gender.MALE);
        m.setStatus(MemberStatus.ACTIVE);
        m.setJoinDate(LocalDate.now().minusMonths(1));
        return memberRepository.save(m);
    }

    @Test
    @DisplayName("Attendance filters (All Dates, month, range, role, status, memberId, trainerId), stats & checkout edits work accurately")
    void testAttendanceFiltersStatsAndEdits() throws Exception {
        Member member = createMember(ownerA, "PF-101", "Vihan", "Malhotra", "9800011101");
        Trainer trainer = createTrainer(ownerA, "TR-101", "Priya Sharma", "Yoga & Mobility", "9800022201", "31000");

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate lastMonthDay = today.minusMonths(2).withDayOfMonth(15);

        Attendance aPresentInGym = new Attendance(member, LocalDateTime.of(today, LocalTime.of(7, 0)), null, "PRESENT", "Admin", "Main Floor");
        aPresentInGym.setUser(ownerA);
        aPresentInGym = attendanceRepository.save(aPresentInGym);

        Attendance aCheckedOut = new Attendance(member, LocalDateTime.of(yesterday, LocalTime.of(8, 0)), LocalDateTime.of(yesterday, LocalTime.of(9, 15)), "PRESENT", "Admin", "Main Floor");
        aCheckedOut.setUser(ownerA);
        aCheckedOut = attendanceRepository.save(aCheckedOut);

        Attendance aLateOld = new Attendance(member, LocalDateTime.of(lastMonthDay, LocalTime.of(10, 30)), null, "LATE", "Admin", "Main Floor");
        aLateOld.setUser(ownerA);
        attendanceRepository.save(aLateOld);

        Attendance aTrainerHalf = new Attendance();
        aTrainerHalf.setUser(ownerA);
        aTrainerHalf.setTrainer(trainer);
        aTrainerHalf.setIsTrainerAttendance(true);
        aTrainerHalf.setCheckInTime(LocalDateTime.of(today, LocalTime.of(18, 47)));
        aTrainerHalf.setStatus("HALF_DAY");
        attendanceRepository.save(aTrainerHalf);

        // 1. All Dates (no date param) returns all 4 records across dates
        mockMvc.perform(get("/api/v1/attendance")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(4)))
                .andExpect(jsonPath("$.data.content[0].userId", is(ownerA.getId().toString())));

        // 2. Role filter: TRAINER vs MEMBER
        mockMvc.perform(get("/api/v1/attendance")
                        .param("role", "TRAINER")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)))
                .andExpect(jsonPath("$.data.content[0].trainerName", is("Priya Sharma")));

        mockMvc.perform(get("/api/v1/attendance")
                        .param("role", "MEMBER")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(3)));

        // 3. Date range & month filter
        mockMvc.perform(get("/api/v1/attendance")
                        .param("startDate", yesterday.toString())
                        .param("endDate", today.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(3)));

        mockMvc.perform(get("/api/v1/attendance")
                        .param("month", YearMonth.from(lastMonthDay).toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)))
                .andExpect(jsonPath("$.data.content[0].status", is("LATE")));

        // 4. Status IN_GYM vs CHECKED_OUT vs HALF_DAY
        mockMvc.perform(get("/api/v1/attendance")
                        .param("date", today.toString())
                        .param("status", "IN_GYM")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(2)));

        mockMvc.perform(get("/api/v1/attendance")
                        .param("status", "CHECKED_OUT")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)));

        mockMvc.perform(get("/api/v1/attendance")
                        .param("trainerId", trainer.getId().toString())
                        .param("status", "HD")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", is(1)));

        // 5. Stats accuracy for today (1 PRESENT in gym + 1 HALF_DAY in gym)
        mockMvc.perform(get("/api/v1/attendance/stats")
                        .param("date", today.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.onTimeCheckInsToday", is(1)))
                .andExpect(jsonPath("$.data.halfDayCount", is(1)))
                .andExpect(jsonPath("$.data.currentlyInGym", is(2)))
                .andExpect(jsonPath("$.data.checkedOutCount", is(0)))
                .andExpect(jsonPath("$.data.totalRecords", is(2)));

        // 6. Checkout with status & notes, then clear checkOutTime with ""
        mockMvc.perform(post("/api/v1/attendance/" + aPresentInGym.getId() + "/checkout")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "checkOutTime", "08:30 AM",
                                "status", "LATE",
                                "notes", "Left after cardio"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.checkedOut", is(true)))
                .andExpect(jsonPath("$.data.status", is("LATE")))
                .andExpect(jsonPath("$.data.notes", is("Left after cardio")));

        mockMvc.perform(put("/api/v1/attendance/" + aCheckedOut.getId())
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "checkOutTime", ""
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.checkedOut", is(false)))
                .andExpect(jsonPath("$.data.checkOutTime", nullValue()));
    }

    @Test
    @DisplayName("Trainer attendance upsert avoids duplicates, hides midnight placeholder on off-days, updates overtime and daily stats")
    void testTrainerUpsertOvertimeAndDailyStats() throws Exception {
        Trainer t1 = createTrainer(ownerA, "TR-201", "Priya Sharma", "Yoga", "9111111111", "31000");
        Trainer t2 = createTrainer(ownerA, "TR-202", "Rohit Raj", "Strength", "9222222222", "30000");
        String today = LocalDate.now().toString();

        // Mark t1 as P (PRESENT)
        MvcResult firstMark = mockMvc.perform(post("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", t1.getId(),
                                "date", today,
                                "status", "P",
                                "checkInTime", "09:00 AM"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("PRESENT")))
                .andExpect(jsonPath("$.data.checkInTimeFormatted", is("09:00 AM")))
                .andReturn();
        String firstId = objectMapper.readTree(firstMark.getResponse().getContentAsString()).path("data").path("id").asText();

        // Upsert t1 same date as HD -> updates same row instead of creating duplicate
        mockMvc.perform(put("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", t1.getId(),
                                "date", today,
                                "status", "HD"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(firstId)))
                .andExpect(jsonPath("$.data.status", is("HALF_DAY")))
                .andExpect(jsonPath("$.data.checkInTimeFormatted", is("09:00 AM")));

        assertEquals(1, attendanceRepository.findByUserIdAndTrainerIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
                ownerA.getId(), t1.getId(), LocalDate.now().atStartOfDay(), LocalDate.now().atTime(LocalTime.MAX)).size());

        // Mark t2 as WO (off-day) -> checkInTime should be omitted (null / "")
        mockMvc.perform(post("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", t2.getId(),
                                "date", today,
                                "status", "WO"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("WEEKLY_OFF")))
                .andExpect(jsonPath("$.data.checkInTime", nullValue()))
                .andExpect(jsonPath("$.data.checkInTimeFormatted", is("")));

        // Update overtime on t1's attendance record via PATCH
        mockMvc.perform(patch("/api/v1/attendance/" + firstId + "/overtime")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "overtimeHours", 2.5,
                                "overtimePay", 750,
                                "overtimeNotes", "Extra evening batch"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.overtimeHours", is(2.5)))
                .andExpect(jsonPath("$.data.overtimePay", is(750)))
                .andExpect(jsonPath("$.data.overtimeNotes", is("Extra evening batch")));

        // Verify daily stats
        mockMvc.perform(get("/api/v1/attendance/trainer/stats")
                        .param("date", today)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.presentCount", is(0)))
                .andExpect(jsonPath("$.data.halfDayCount", is(1)))
                .andExpect(jsonPath("$.data.weeklyOffCount", is(1)))
                .andExpect(jsonPath("$.data.totalTrainers", is(2)));
    }

    @Test
    @DisplayName("Trainer payroll config, calculation math (Monthly/Daily/Hourly), overview totals & payments work accurately")
    void testPayrollCalculationsAndPayments() throws Exception {
        YearMonth month = YearMonth.of(2026, 12); // 31 days
        Trainer tMonthly = createTrainer(ownerA, "TR-301", "Priya Sharma", "Yoga & Mobility", "9333333331", "31000");
        Trainer tDaily = createTrainer(ownerA, "TR-302", "Vikram Singh", "CrossFit", "9333333332", "1000");
        Trainer tHourly = createTrainer(ownerA, "TR-303", "Meera Nair", "Pilates", "9333333333", "200");

        // Configure Monthly trainer with opening balance (TO_PAY 500) + lastMonthDue 1000
        mockMvc.perform(put("/api/v1/trainers/" + tMonthly.getId() + "/payroll-config")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "payoutType", "Monthly",
                                "salary", 31000,
                                "salaryCycle", "Date 5 of every month",
                                "openingBalance", 500,
                                "openingBalanceType", "TO_PAY",
                                "lastMonthDue", 1000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.perDayRate").doesNotExist())
                .andExpect(jsonPath("$.data.salaryCycle", is("Date 5 of every month")));

        // Mark 1 PRESENT, 1 HALF_DAY, 1 PAID_LEAVE, 1 WEEKLY_OFF, 1 ABSENT + 500 overtime
        // perDayRate = 31000 / 31 = 1000
        // earnings = 1000 + 500 + 1000 + 1000 + 500 = 4000
        upsertTrainerDay(tokenA, tMonthly.getId(), "2026-12-01", "P", 2.0, 500);
        upsertTrainerDay(tokenA, tMonthly.getId(), "2026-12-02", "HD", 0.0, 0);
        upsertTrainerDay(tokenA, tMonthly.getId(), "2026-12-03", "PL", 0.0, 0);
        upsertTrainerDay(tokenA, tMonthly.getId(), "2026-12-04", "WO", 0.0, 0);
        upsertTrainerDay(tokenA, tMonthly.getId(), "2026-12-05", "A", 0.0, 0);

        // Configure Daily trainer (weekly off pays 0!) with ADVANCE opening balance 200
        mockMvc.perform(put("/api/v1/trainers/" + tDaily.getId() + "/payroll-config")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "payoutType", "Daily",
                                "salary", 1000,
                                "openingBalance", 200,
                                "openingBalanceType", "ADVANCE",
                                "lastMonthDue", 0
                        ))))
                .andExpect(status().isOk());
        upsertTrainerDay(tokenA, tDaily.getId(), "2026-12-01", "P", 0.0, 0);
        upsertTrainerDay(tokenA, tDaily.getId(), "2026-12-02", "WO", 0.0, 0); // 0 pay on Daily

        // Configure Hourly trainer (perDayRate = 200 * 8 = 1600)
        mockMvc.perform(put("/api/v1/trainers/" + tHourly.getId() + "/payroll-config")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "payoutType", "Hourly",
                                "salary", 200
                        ))))
                .andExpect(status().isOk());
        upsertTrainerDay(tokenA, tHourly.getId(), "2026-12-01", "HD", 0.0, 0); // 800

        // Payment validation: 0 or negative returns 400
        mockMvc.perform(post("/api/v1/trainers/" + tMonthly.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "Advance",
                                "date", "2026-12-10",
                                "amount", 0,
                                "method", "UPI"
                        ))))
                .andExpect(status().isBadRequest());

        // Record Advance payment 1200 + Salary payment 800 for tMonthly
        MvcResult advRes = mockMvc.perform(post("/api/v1/trainers/" + tMonthly.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "Advance",
                                "date", "2026-12-10",
                                "amount", 1200,
                                "method", "UPI",
                                "remarks", "Mid-month advance"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.amount", closeTo(1200.0, 0.01)))
                .andReturn();
        String advId = objectMapper.readTree(advRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/trainers/" + tMonthly.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "Salary",
                                "date", "2026-12-15",
                                "amount", 800,
                                "method", "Bank Transfer"
                        ))))
                .andExpect(status().isCreated());

        // Monthly summary: opening(+500) + due(1000) + earnings(4000) - payments(2000) = 3500
        mockMvc.perform(get("/api/v1/trainers/" + tMonthly.getId() + "/payroll")
                        .param("month", month.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.perDayRate", closeTo(1000.0, 0.01)))
                .andExpect(jsonPath("$.data.presentDays", is(1)))
                .andExpect(jsonPath("$.data.halfDays", is(1)))
                .andExpect(jsonPath("$.data.paidLeaveDays", is(1)))
                .andExpect(jsonPath("$.data.weeklyOffDays", is(1)))
                .andExpect(jsonPath("$.data.absentDays", is(1)))
                .andExpect(jsonPath("$.data.overtimeHours", closeTo(2.0, 0.01)))
                .andExpect(jsonPath("$.data.totalOvertimePay", closeTo(500.0, 0.01)))
                .andExpect(jsonPath("$.data.totalEarnings", closeTo(4000.0, 0.01)))
                .andExpect(jsonPath("$.data.advanceTotal", closeTo(1200.0, 0.01)))
                .andExpect(jsonPath("$.data.totalPayments", closeTo(2000.0, 0.01)))
                .andExpect(jsonPath("$.data.balance", closeTo(3500.0, 0.01)))
                .andExpect(jsonPath("$.data.payments", hasSize(2)))
                .andExpect(jsonPath("$.data.attendanceRecords", hasSize(5)));

        // Daily trainer balance: -200 + 0 + 1000 (WO = 0) - 0 = 800
        mockMvc.perform(get("/api/v1/trainers/" + tDaily.getId() + "/payroll")
                        .param("month", month.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.weeklyOffPay", closeTo(0.0, 0.01)))
                .andExpect(jsonPath("$.data.openingSigned", closeTo(-200.0, 0.01)))
                .andExpect(jsonPath("$.data.balance", closeTo(800.0, 0.01)));

        // Hourly trainer balance: 0 + 0 + 800 - 0 = 800
        mockMvc.perform(get("/api/v1/trainers/" + tHourly.getId() + "/payroll")
                        .param("month", month.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.perDayRate", closeTo(1600.0, 0.01)))
                .andExpect(jsonPath("$.data.balance", closeTo(800.0, 0.01)));

        // Overview totals: lastMonthDue = 1000, balance = 3500 + 800 + 800 = 5100
        mockMvc.perform(get("/api/v1/trainers/payroll")
                        .param("month", month.toString())
                        .param("date", "2026-12-01")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows", hasSize(3)))
                .andExpect(jsonPath("$.data.totalLastMonthDue", closeTo(1000.0, 0.01)))
                .andExpect(jsonPath("$.data.totalBalance", closeTo(5100.0, 0.01)))
                .andExpect(jsonPath("$.data.dailyCounts.presentCount", is(2)))
                .andExpect(jsonPath("$.data.dailyCounts.halfDayCount", is(1)));

        // Delete advance payment -> balance increases by 1200 to 4700
        mockMvc.perform(delete("/api/v1/trainers/" + tMonthly.getId() + "/payments/" + advId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/trainers/" + tMonthly.getId() + "/payroll")
                        .param("month", month.toString())
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.balance", closeTo(4700.0, 0.01)))
                .andExpect(jsonPath("$.data.payments", hasSize(1)));
    }

    @Test
    @DisplayName("Strict multi-tenant isolation blocks cross-account access across ALL trainer attendance & payroll endpoints")
    void testStrictMultiTenantIsolation() throws Exception {
        Trainer trainerA = createTrainer(ownerA, "TR-401", "Priya A", "Yoga", "9444444441", "30000");
        String today = LocalDate.now().toString();

        MvcResult markRes = mockMvc.perform(post("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", trainerA.getId(),
                                "date", today,
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String attendanceAId = objectMapper.readTree(markRes.getResponse().getContentAsString()).path("data").path("id").asText();

        MvcResult payRes = mockMvc.perform(post("/api/v1/trainers/" + trainerA.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "Salary",
                                "date", today,
                                "amount", 5000,
                                "method", "Cash"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String paymentAId = objectMapper.readTree(payRes.getResponse().getContentAsString()).path("data").path("id").asText();

        // Unauthenticated requests -> 401
        mockMvc.perform(get("/api/v1/attendance/trainer")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/trainers/payroll")).andExpect(status().isUnauthorized());

        // Account B sees ONLY empty lists / zero counts
        mockMvc.perform(get("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        mockMvc.perform(get("/api/v1/attendance/trainer/stats")
                        .param("date", today)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.presentCount", is(0)))
                .andExpect(jsonPath("$.data.totalTrainers", is(0)));

        mockMvc.perform(get("/api/v1/trainers/payroll")
                        .param("date", today)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows", hasSize(0)))
                .andExpect(jsonPath("$.data.totalBalance", closeTo(0.0, 0.01)));

        // Account B gets 403 Forbidden trying to touch Account A's trainer / attendance / config / payroll / payment
        mockMvc.perform(get("/api/v1/attendance/trainer")
                        .param("trainerId", trainerA.getId().toString())
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", trainerA.getId(),
                                "date", today,
                                "status", "ABSENT"
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/attendance/" + attendanceAId + "/overtime")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "overtimeHours", 5,
                                "overtimePay", 9999
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/trainers/" + trainerA.getId() + "/payroll-config")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/trainers/" + trainerA.getId() + "/payroll-config")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("salary", 1))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/trainers/" + trainerA.getId() + "/payroll")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/trainers/" + trainerA.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/trainers/" + trainerA.getId() + "/payments")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "type", "Salary",
                                "date", today,
                                "amount", 100,
                                "method", "Cash"
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/trainers/" + trainerA.getId() + "/payments/" + paymentAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }

    private void upsertTrainerDay(String token, UUID trainerId, String date, String status, double otHours, double otPay) throws Exception {
        mockMvc.perform(post("/api/v1/attendance/trainer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "trainerId", trainerId,
                                "date", date,
                                "status", status,
                                "overtimeHours", otHours,
                                "overtimePay", otPay
                        ))))
                .andExpect(status().isOk());
    }
}

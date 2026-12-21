package com.example.prabhim.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.prabhim.dto.LoginRequest;
import com.example.prabhim.dto.RegisterRequest;
import com.example.prabhim.dto.diet.DietProtocolCreateRequest;
import com.example.prabhim.dto.member.MemberCreateRequest;
import com.example.prabhim.dto.plan.MembershipPlanCreateRequest;
import com.example.prabhim.dto.trainer.TrainerCreateRequest;
import com.example.prabhim.dto.workout.WorkoutRoutineCreateRequest;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.MemberStatus;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.DietPlanRepository;
import com.example.prabhim.repository.MemberActivityLogRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.MembershipPlanRepository;
import com.example.prabhim.repository.MembershipRepository;
import com.example.prabhim.repository.PaymentRepository;
import com.example.prabhim.repository.SessionRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.repository.UserRepository;
import com.example.prabhim.repository.WorkoutExerciseRepository;
import com.example.prabhim.repository.WorkoutRoutineRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@TestPropertySource(properties = "app.seed-demo-data=false")
class MultiTenantIsolationTest {

    @Autowired
    private WebApplicationContext context;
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
    private DietPlanRepository dietPlanRepository;
    @Autowired
    private WorkoutRoutineRepository workoutRoutineRepository;
    @Autowired
    private WorkoutExerciseRepository workoutExerciseRepository;

    private MockMvc mockMvc;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        dietPlanRepository.deleteAll();
        workoutExerciseRepository.deleteAll();
        workoutRoutineRepository.deleteAll();
        attendanceRepository.deleteAll();
        membershipRepository.deleteAll();
        paymentRepository.deleteAll();
        memberActivityLogRepository.deleteAll();
        memberRepository.deleteAll();
        membershipPlanRepository.deleteAll();
        trainerRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        tokenA = registerAndLogin("owner.a@example.com", "OwnerA@12345", "Owner", "Alpha");
        tokenB = registerAndLogin("owner.b@example.com", "OwnerB@12345", "Owner", "Beta");
    }

    private String registerAndLogin(String email, String password, String firstName, String lastName) throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setEmail(email);
        reg.setPassword(password);
        reg.setPasswordConfirm(password);
        reg.setFirstName(firstName);
        reg.setLastName(lastName);

        mockMvc.perform(post("/api/v1/auth/register/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setEmailVerified(true);
        userRepository.save(user);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("data").get("access").asText();
    }

    @Test
    @DisplayName("Two accounts MUST NOT see, modify, or delete each other's data across all modules")
    void testCompleteAccountIsolation() throws Exception {
        // 1. Account A creates one record of every type
        MemberCreateRequest memA = new MemberCreateRequest();
        memA.setFirstName("Alice");
        memA.setLastName("Alpha");
        memA.setEmail("shared.member@example.com");
        memA.setPhone("9000000001");
        memA.setMemberCode("PF-9001");
        memA.setStatus(MemberStatus.ACTIVE);
        String memberAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/members")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(memA)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        MembershipPlanCreateRequest planA = new MembershipPlanCreateRequest();
        planA.setName("Gold Pass");
        planA.setPrice(new BigDecimal("3000.00"));
        planA.setDurationMonths(3);
        String planAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/membership-plans")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(planA)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        TrainerCreateRequest trA = new TrainerCreateRequest();
        trA.setFullName("Coach Alpha");
        trA.setEmail("shared.coach@example.com");
        trA.setPhone("9000000002");
        trA.setSpecialization("Strength");
        String trainerAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/trainers")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(trA)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        String attendanceAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/attendance/mark")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "memberId", memberAId,
                                "date", LocalDate.now().toString(),
                                "checkInTime", "07:00",
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        String paymentAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/payments")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "memberId", memberAId,
                                "amount", 3000,
                                "paymentMethod", "UPI",
                                "status", "PAID"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        DietProtocolCreateRequest dietA = new DietProtocolCreateRequest();
        dietA.setName("Alpha Diet");
        dietA.setCalorieTarget(2400);
        dietA.setCreatorEmail("owner.b@example.com"); // Attempt to spoof owner B on create
        String dietAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/diets")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dietA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.creatorEmail", is("owner.a@example.com")))
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        WorkoutRoutineCreateRequest woA = new WorkoutRoutineCreateRequest();
        woA.setName("Alpha Workout");
        woA.setCreatorEmail("owner.b@example.com"); // Attempt to spoof owner B on create
        String workoutAId = objectMapper.readTree(mockMvc.perform(post("/api/v1/workouts")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(woA)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asText();

        // 2. Account B logs in: must see ZERO records from Account A, even if passing spoofing headers/params
        mockMvc.perform(get("/api/v1/members?creatorEmail=owner.a@example.com")
                        .header("Authorization", "Bearer " + tokenB)
                        .header("X-Tenant-ID", "owner.a@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/members/stats").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRecords", is(0)));

        mockMvc.perform(get("/api/v1/membership-plans").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        mockMvc.perform(get("/api/v1/trainers?tenantId=owner.a@example.com")
                        .header("Authorization", "Bearer " + tokenB)
                        .header("X-Tenant-ID", "owner.a@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/attendance?tenantId=owner.a@example.com")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/payments").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/diets").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/workouts?creatorEmail=owner.a@example.com")
                        .header("Authorization", "Bearer " + tokenB)
                        .header("X-Creator-Email", "owner.a@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));

        mockMvc.perform(get("/api/v1/reports").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.members.total", is(0)))
                .andExpect(jsonPath("$.data.revenue.total", is(0)))
                .andExpect(jsonPath("$.data.trainers", hasSize(0)));

        mockMvc.perform(get("/api/v1/members/trainers").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        // 3. Account B MUST receive 403 Forbidden trying to read or delete Account A's records by ID
        mockMvc.perform(get("/api/v1/members/" + memberAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/members/" + memberAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/membership-plans/" + planAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/trainers/" + trainerAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attendance/" + attendanceAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/payments/" + paymentAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/diets/" + dietAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/workouts/" + workoutAId).header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        // 4. Account B CAN create records using the SAME member email, member code, plan name, and trainer email
        MemberCreateRequest memB = new MemberCreateRequest();
        memB.setFirstName("Bob");
        memB.setLastName("Beta");
        memB.setEmail("shared.member@example.com");
        memB.setMemberCode("PF-9001");
        memB.setStatus(MemberStatus.ACTIVE);
        mockMvc.perform(post("/api/v1/members")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(memB)))
                .andExpect(status().isCreated());

        MembershipPlanCreateRequest planB = new MembershipPlanCreateRequest();
        planB.setName("Gold Pass");
        planB.setPrice(new BigDecimal("3500.00"));
        planB.setDurationMonths(3);
        mockMvc.perform(post("/api/v1/membership-plans")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(planB)))
                .andExpect(status().isCreated());

        TrainerCreateRequest trB = new TrainerCreateRequest();
        trB.setFullName("Coach Beta");
        trB.setEmail("shared.coach@example.com");
        trB.setPhone("9000000099");
        mockMvc.perform(post("/api/v1/trainers")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(trB)))
                .andExpect(status().isCreated());

        // 5. Account A still sees ONLY its own records (not Account B's!)
        mockMvc.perform(get("/api/v1/members").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].fullName", is("Alice Alpha")));

        mockMvc.perform(get("/api/v1/trainers").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].fullName", is("Coach Alpha")));

        mockMvc.perform(get("/api/v1/membership-plans").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].price", is(3000.0)));

        // 6. Unauthenticated GET to business endpoints must return 401
        mockMvc.perform(get("/api/v1/members")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/trainers")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/diets")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/workouts")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/payments")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/attendance")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/membership-plans")).andExpect(status().isUnauthorized());
    }
}

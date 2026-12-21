package com.example.prabhim.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.prabhim.dto.LoginRequest;
import com.example.prabhim.dto.RegisterRequest;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.MemberStatus;
import com.example.prabhim.repository.AttendanceRepository;
import com.example.prabhim.repository.MemberActivityLogRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.MembershipPlanRepository;
import com.example.prabhim.repository.MembershipRepository;
import com.example.prabhim.repository.PaymentRepository;
import com.example.prabhim.repository.SessionRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
class PaymentControllerTest {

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

    private String authToken;
    private Member testMember;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        attendanceRepository.deleteAll();
        membershipRepository.deleteAll();
        paymentRepository.deleteAll();
        memberActivityLogRepository.deleteAll();
        memberRepository.deleteAll();
        membershipPlanRepository.deleteAll();
        trainerRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        RegisterRequest registerReq = new RegisterRequest();
        registerReq.setEmail("billing@prabhimfit.com");
        registerReq.setPassword("Billing@12345");
        registerReq.setPasswordConfirm("Billing@12345");
        registerReq.setFirstName("Amit");
        registerReq.setLastName("Patel");

        mockMvc.perform(post("/api/v1/auth/register/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmail("billing@prabhimfit.com").orElseThrow();
        user.setEmailVerified(true);
        user.setStaff(true);
        userRepository.save(user);

        LoginRequest loginReq = new LoginRequest("billing@prabhimfit.com", "Billing@12345");
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        this.authToken = json.get("data").get("access").asText();

        Member m = new Member();
        m.setUser(user);
        m.setMemberCode("PF-5482");
        m.setFirstName("Amit");
        m.setLastName("");
        m.setEmail("a7@gmail.com");
        m.setPhone("6734344792");
        m.setStatus(MemberStatus.ACTIVE);
        m.setJoinDate(LocalDate.of(2026, 12, 14));
        this.testMember = memberRepository.save(m);
    }

    @Test
    @DisplayName("1. Create and Edit Payment with Frontend Date-Only String & Flexible IDs")
    void testCreateAndUpdatePaymentWithDateOnlyPayload() throws Exception {
        Map<String, Object> createPayload = new LinkedHashMap<>();
        createPayload.put("memberId", testMember.getId().toString());
        createPayload.put("membershipPlanId", "plan-basic");
        createPayload.put("planName", "Basic Fitness");
        createPayload.put("amount", 1500);
        createPayload.put("paymentMethod", "CARD");
        createPayload.put("status", "Paid");
        createPayload.put("paymentDate", "2026-12-14");
        createPayload.put("description", "Initial voucher");

        MvcResult createResult = mockMvc.perform(post("/api/v1/payments")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data._id", notNullValue()))
                .andExpect(jsonPath("$.data.paymentMethod", is("CARD")))
                .andReturn();

        String paymentId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .path("data").path("id").asText();

        Map<String, Object> updatePayload = new LinkedHashMap<>();
        updatePayload.put("memberId", testMember.getId().toString());
        updatePayload.put("membershipPlanId", "");
        updatePayload.put("amount", "1800");
        updatePayload.put("paymentMethod", "CARD");
        updatePayload.put("status", "PAID");
        updatePayload.put("paymentDate", "2026-12-14");
        updatePayload.put("description", "Updated voucher");

        mockMvc.perform(put("/api/v1/payments/" + paymentId + "/")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.amount", is(1800)))
                .andExpect(jsonPath("$.data.description", is("Updated voucher")));
    }

    @Test
    @DisplayName("2. Create Payment with Client UUID and Update/Get/Delete Using Client UUID")
    void testPaymentLookupByClientUuid() throws Exception {
        UUID clientPaymentUuid = UUID.randomUUID();
        Map<String, Object> createPayload = new LinkedHashMap<>();
        createPayload.put("id", clientPaymentUuid.toString());
        createPayload.put("_id", clientPaymentUuid.toString());
        createPayload.put("memberId", testMember.getId().toString());
        createPayload.put("memberCode", "PF-5482");
        createPayload.put("amount", 750);
        createPayload.put("paymentMethod", "Card");
        createPayload.put("status", "PENDING");
        createPayload.put("paymentDate", "2026-12-20");

        mockMvc.perform(post("/api/v1/payments")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/payments/" + clientPaymentUuid)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount", is(750.0)));

        mockMvc.perform(put("/api/v1/payments/" + clientPaymentUuid)
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "amount", 1500,
                                "status", "PAID",
                                "paymentDate", "2026-12-20"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("PAID")));

        mockMvc.perform(delete("/api/v1/payments/" + clientPaymentUuid)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }
}

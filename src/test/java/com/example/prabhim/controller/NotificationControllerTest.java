package com.example.prabhim.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.prabhim.dto.LoginRequest;
import com.example.prabhim.dto.RegisterRequest;
import com.example.prabhim.dto.notification.NotificationCreateRequest;
import com.example.prabhim.entity.User;
import com.example.prabhim.repository.NotificationRepository;
import com.example.prabhim.repository.SessionRepository;
import com.example.prabhim.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
class NotificationControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        notificationRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        tokenA = registerAndLogin("notif_a@gymos.com", "Admin@12345", "Alice", "Admin");
        tokenB = registerAndLogin("notif_b@gymos.com", "Admin@12345", "Bob", "Admin");
    }

    @AfterEach
    void tearDown() {
        notificationRepository.deleteAll();
        sessionRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String registerAndLogin(String email, String password, String firstName, String lastName) throws Exception {
        RegisterRequest registerReq = new RegisterRequest();
        registerReq.setEmail(email);
        registerReq.setPassword(password);
        registerReq.setPasswordConfirm(password);
        registerReq.setFirstName(firstName);
        registerReq.setLastName(lastName);

        mockMvc.perform(post("/api/v1/auth/register/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated());

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setEmailVerified(true);
        userRepository.save(user);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        return json.path("data").path("access").asText();
    }

    private NotificationCreateRequest sampleNotification(String title, String message, String type) {
        NotificationCreateRequest req = new NotificationCreateRequest();
        req.setTitle(title);
        req.setMessage(message);
        req.setType(type);
        req.setPriority("high");
        req.setActionUrl("/admin/payments");
        req.setActionLabel("View Payment");
        return req;
    }

    @Test
    @DisplayName("1. Reject Unauthenticated Requests (401 Unauthorized)")
    void testUnauthenticatedRequestsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)));

        mockMvc.perform(put("/api/v1/notifications/read-all"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/v1/notifications/" + UUID.randomUUID() + "/read"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/v1/notifications/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("2. Create, List, Mark Read, Mark All Read, and Delete with Account Isolation")
    void testNotificationLifecycleAndIsolation() throws Exception {
        // Initially empty
        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(0)));

        // Create two notifications for Account A
        MvcResult create1 = mockMvc.perform(post("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                sampleNotification("Payment Received", "Received Rs 2500 via UPI", "PAYMENT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data._id", notNullValue()))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.isRead", is(false)))
                .andExpect(jsonPath("$.data.tenantId", is("notif_a@gymos.com")))
                .andExpect(jsonPath("$.data.creatorEmail", is("notif_a@gymos.com")))
                .andReturn();

        String notifId1 = objectMapper.readTree(create1.getResponse().getContentAsString())
                .path("data").path("_id").asText();

        MvcResult create2 = mockMvc.perform(post("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                sampleNotification("Renewal Alert", "Membership expires in 3 days", "MEMBERSHIP"))))
                .andExpect(status().isCreated())
                .andReturn();

        String notifId2 = objectMapper.readTree(create2.getResponse().getContentAsString())
                .path("data").path("_id").asText();

        // Account A sees 2 notifications; Account B sees 0
        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        // Account B cannot mark or delete Account A's notification
        mockMvc.perform(put("/api/v1/notifications/" + notifId1 + "/read")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/notifications/" + notifId1)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Non-UUID local fallback ID returns 404 cleanly instead of 400/500
        mockMvc.perform(put("/api/v1/notifications/bday-123-2026-12-14/read")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());

        // Mark single as read
        mockMvc.perform(put("/api/v1/notifications/" + notifId1 + "/read")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isRead", is(true)));

        // Mark all as read
        mockMvc.perform(put("/api/v1/notifications/read-all")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].isRead", is(true)))
                .andExpect(jsonPath("$.data[1].isRead", is(true)));

        // Delete one notification
        mockMvc.perform(delete("/api/v1/notifications/" + notifId2)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // Clear all notifications
        mockMvc.perform(delete("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }
}

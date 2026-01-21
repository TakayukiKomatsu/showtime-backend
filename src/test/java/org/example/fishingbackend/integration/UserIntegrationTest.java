package org.example.fishingbackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.fishingbackend.auth.dto.AuthResponse;
import org.example.fishingbackend.auth.dto.LoginRequest;
import org.example.fishingbackend.auth.dto.SignupRequest;
import org.example.fishingbackend.auth.dto.SignupResponse;
import org.example.fishingbackend.user.dto.CreateUserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String accessToken;
    private UUID organizationId;

    @BeforeEach
    void setUp() throws Exception {
        // Create organization and get token
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String uniqueSlug = "user-test-org-" + uniqueSuffix;
        SignupRequest signupRequest = new SignupRequest(
                "User Test Organization " + uniqueSuffix,
                uniqueSlug,
                "Admin",
                "admin-" + uniqueSlug + "@test.com",
                "password123"
        );

        MvcResult signupResult = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        SignupResponse signupResponse = objectMapper.readValue(
                signupResult.getResponse().getContentAsString(),
                SignupResponse.class
        );

        organizationId = signupResponse.organizationId();

        // Login to get token
        LoginRequest loginRequest = new LoginRequest(
                organizationId,
                signupResponse.email(),
                "password123"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class
        );

        accessToken = authResponse.accessToken();
    }

    @Test
    void shouldCreateUserInOrganization() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "New User",
                "newuser@test.com",
                "password123",
                Set.of()
        );

        mockMvc.perform(post("/api/organizations/{orgId}/users", organizationId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("New User"))
                .andExpect(jsonPath("$.email").value("newuser@test.com"))
                .andExpect(jsonPath("$.organizationId").value(organizationId.toString()))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldGetUsersByOrganization() throws Exception {
        mockMvc.perform(get("/api/organizations/{orgId}/users", organizationId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").exists());
    }

    @Test
    void shouldRequireAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/organizations/{orgId}/users", organizationId))
                .andExpect(status().isForbidden());
    }
}

package org.example.fishingbackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.fishingbackend.auth.dto.AuthResponse;
import org.example.fishingbackend.auth.dto.LoginRequest;
import org.example.fishingbackend.auth.dto.SignupRequest;
import org.example.fishingbackend.auth.dto.SignupResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoleProtectedEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String adminToken;
    private UUID organizationId;

    @BeforeEach
    void setUp() throws Exception {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String uniqueSlug = "role-test-org-" + uniqueSuffix;
        SignupRequest signupRequest = new SignupRequest(
                "Role Test Organization " + uniqueSuffix,
                uniqueSlug,
                "Admin User",
                "admin-" + uniqueSlug + "@roletest.com",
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

        // Login as admin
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

        adminToken = authResponse.accessToken();

        // Verify admin has expected permissions
        assertThat(authResponse.roles()).contains("ADMIN");
        assertThat(authResponse.permissions()).contains("ORG_ADMIN");
    }

    @Test
    void adminShouldAccessRoleManagement() throws Exception {
        mockMvc.perform(get("/api/organizations/{orgId}/roles", organizationId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void adminShouldAccessPermissions() throws Exception {
        mockMvc.perform(get("/api/permissions")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void authenticatedUserCanAccessMeEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.organizationId").value(organizationId.toString()))
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.permissions").isArray());
    }
}

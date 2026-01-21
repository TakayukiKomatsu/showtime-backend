package org.example.fishingbackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.fishingbackend.auth.dto.AuthResponse;
import org.example.fishingbackend.auth.dto.LoginRequest;
import org.example.fishingbackend.auth.dto.SignupRequest;
import org.example.fishingbackend.auth.dto.SignupResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldSignupCreateOrganizationAndAdminUser() throws Exception {
        SignupRequest request = new SignupRequest(
                "Test Organization",
                "test-org",
                "Admin User",
                "admin@test-org.com",
                "password123"
        );

        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.organizationId").exists())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.organizationName").value("Test Organization"))
                .andExpect(jsonPath("$.organizationSlug").value("test-org"))
                .andExpect(jsonPath("$.email").value("admin@test-org.com"))
                .andReturn();

        SignupResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                SignupResponse.class
        );

        assertThat(response.organizationId()).isNotNull();
        assertThat(response.userId()).isNotNull();
    }

    @Test
    void shouldLoginAndReturnJwt() throws Exception {
        // First, signup
        SignupRequest signupRequest = new SignupRequest(
                "Login Test Org",
                "login-test-org",
                "Login User",
                "login@test.com",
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

        // Then, login
        LoginRequest loginRequest = new LoginRequest(
                signupResponse.organizationId(),
                "login@test.com",
                "password123"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.organizationId").exists())
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.permissions").isArray())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class
        );

        assertThat(authResponse.accessToken()).isNotBlank();
        assertThat(authResponse.refreshToken()).isNotBlank();
        assertThat(authResponse.roles()).contains("ADMIN");
        assertThat(authResponse.permissions()).isNotEmpty();
    }

    @Test
    void shouldRejectLoginWithInvalidCredentials() throws Exception {
        // Signup first
        SignupRequest signupRequest = new SignupRequest(
                "Invalid Login Test",
                "invalid-login-test",
                "Test User",
                "invalid@test.com",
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

        // Try login with wrong password
        LoginRequest loginRequest = new LoginRequest(
                signupResponse.organizationId(),
                "invalid@test.com",
                "wrongpassword"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
}

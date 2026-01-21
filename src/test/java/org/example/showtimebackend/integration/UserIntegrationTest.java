package org.example.showtimebackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.showtimebackend.auth.dto.AuthResponse;
import org.example.showtimebackend.auth.dto.LoginRequest;
import org.example.showtimebackend.auth.dto.SignupRequest;
import org.example.showtimebackend.auth.dto.SignupResponse;
import org.example.showtimebackend.user.dto.CreateUserRequest;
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
    private UUID studioId;

    @BeforeEach
    void setUp() throws Exception {
        // Create studio and get token
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String uniqueSlug = "user-test-studio-" + uniqueSuffix;
        SignupRequest signupRequest = new SignupRequest(
                "User Test Studio " + uniqueSuffix,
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

        studioId = signupResponse.studioId();

        // Login to get token
        LoginRequest loginRequest = new LoginRequest(
                studioId,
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
    void shouldCreateUserInStudio() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "New User",
                "newuser@test.com",
                "password123",
                Set.of()
        );

        mockMvc.perform(post("/api/studios/{studioId}/users", studioId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("New User"))
                .andExpect(jsonPath("$.email").value("newuser@test.com"))
                .andExpect(jsonPath("$.studioId").value(studioId.toString()))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldGetUsersByStudio() throws Exception {
        mockMvc.perform(get("/api/studios/{studioId}/users", studioId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").exists());
    }

    @Test
    void shouldRequireAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/studios/{studioId}/users", studioId))
                .andExpect(status().isForbidden());
    }
}

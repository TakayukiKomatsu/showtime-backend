package org.example.showtimebackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.showtimebackend.auth.dto.AuthResponse;
import org.example.showtimebackend.auth.dto.LoginRequest;
import org.example.showtimebackend.auth.dto.SignupRequest;
import org.example.showtimebackend.auth.dto.SignupResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudioIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String accessToken;
    private UUID studioId;

    @BeforeEach
    void setUp() throws Exception {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String uniqueSlug = "studio-test-" + uniqueSuffix;
        SignupRequest signupRequest = new SignupRequest(
                "Studio Test " + uniqueSuffix,
                uniqueSlug,
                "Admin User",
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
    void shouldGetStudioBySlug() throws Exception {
        // Get by slug - should work without auth
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String uniqueSlug = "slug-test-" + uniqueSuffix;

        SignupRequest signupRequest = new SignupRequest(
                "Slug Test Studio " + uniqueSuffix,
                uniqueSlug,
                "Admin",
                "slug-admin-" + uniqueSlug + "@test.com",
                "password123"
        );

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/studios/slug/{slug}", uniqueSlug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Slug Test Studio " + uniqueSuffix))
                .andExpect(jsonPath("$.slug").value(uniqueSlug));
    }

    @Test
    void shouldGetStudioById() throws Exception {
        mockMvc.perform(get("/api/studios/{id}", studioId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studioId.toString()))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRequireAuthForProtectedStudioEndpoints() throws Exception {
        mockMvc.perform(get("/api/studios/{id}", studioId))
                .andExpect(status().isForbidden());
    }
}

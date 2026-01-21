package org.example.fishingbackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.fishingbackend.organization.dto.CreateOrganizationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateOrganization() throws Exception {
        CreateOrganizationRequest request = new CreateOrganizationRequest(
                "Test Company",
                "test-company"
        );

        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Test Company"))
                .andExpect(jsonPath("$.slug").value("test-company"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldGetOrganizationBySlug() throws Exception {
        // Create organization first
        CreateOrganizationRequest request = new CreateOrganizationRequest(
                "Slug Test Company",
                "slug-test-company"
        );

        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Get by slug
        mockMvc.perform(get("/api/organizations/slug/slug-test-company"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Slug Test Company"))
                .andExpect(jsonPath("$.slug").value("slug-test-company"));
    }

    @Test
    void shouldRejectDuplicateOrganization() throws Exception {
        CreateOrganizationRequest request = new CreateOrganizationRequest(
                "Duplicate Test",
                "duplicate-test"
        );

        // First creation should succeed
        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Second creation should fail
        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}

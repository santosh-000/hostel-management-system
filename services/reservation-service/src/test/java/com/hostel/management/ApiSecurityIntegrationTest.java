package com.hostel.management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hostel.management.auth.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void authenticatedUsersCanReadButCannotMutateAdminResources() throws Exception {
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isUnauthorized());

        String authorization = "Bearer "
                + jwtService.issueToken("regular@example.com", "USER", "Regular User");

        mockMvc.perform(get("/api/rooms").header("Authorization", authorization))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/rooms")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomNumber": "101",
                                  "roomType": "Single",
                                  "capacity": 1,
                                  "price": 100
                                }
                                """))
                .andExpect(status().isForbidden());
    }
}

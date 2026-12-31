package com.hostel.management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hostel.management.auth.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GuestServiceIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void guestApiValidatesSharedJwtAndRejectsAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/guests"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/guests")
                        .header(
                                "Authorization",
                                "Bearer " + jwtService.issueToken("guest@example.com", "USER", "Guest User")))
                .andExpect(status().isOk());
    }
}

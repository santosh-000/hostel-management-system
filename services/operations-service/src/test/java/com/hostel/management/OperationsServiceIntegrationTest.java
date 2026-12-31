package com.hostel.management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
class OperationsServiceIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void complaintUsesUserNameFromSharedJwtWithoutCallingIdentityDatabase() throws Exception {
        String token = jwtService.issueToken("guest@example.com", "USER", "Token User");

        mockMvc.perform(post("/api/complaints")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "guestName": "Ignored Client Name",
                                  "category": "Maintenance",
                                  "priority": "NORMAL",
                                  "description": "Light needs repair",
                                  "roomNumber": "101"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.guestName").value("Token User"));
    }

    @Test
    void adminCanPublishDailyMenuAndUsersCanReadIt() throws Exception {
        String date = "2031-02-03";
        String adminToken = jwtService.issueToken("admin@example.com", "ADMIN", "Admin");
        String userToken = jwtService.issueToken("guest@example.com", "USER", "Guest");

        mockMvc.perform(put("/api/meal-menus/" + date)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "breakfast": "Idli\\nSambar",
                                  "lunch": "Rice\\nDal",
                                  "dinner": "Chapati\\nCurry"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.breakfast").value("Idli\nSambar"));

        mockMvc.perform(get("/api/meal-menus")
                        .param("date", date)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value(date))
                .andExpect(jsonPath("$.breakfast").value("Idli\nSambar"))
                .andExpect(jsonPath("$.lunch").value("Rice\nDal"))
                .andExpect(jsonPath("$.dinner").value("Chapati\nCurry"));

        mockMvc.perform(put("/api/meal-menus/" + date)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "breakfast": "Other",
                                  "lunch": "Other",
                                  "dinner": "Other"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void smsNotificationsRequireAdminAndConfiguredProvider() throws Exception {
        String adminToken = jwtService.issueToken("admin@example.com", "ADMIN", "Admin");
        String userToken = jwtService.issueToken("guest@example.com", "USER", "Guest");
        String request = """
                {
                  "phone": "9876543210",
                  "message": "Registration update"
                }
                """;

        mockMvc.perform(post("/api/notifications/sms")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/notifications/sms")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("SMS provider credentials are not configured"));
    }
}

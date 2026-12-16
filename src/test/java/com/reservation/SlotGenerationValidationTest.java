package com.reservation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that the bulk slot-generation web forms bind GenerateSlotsRequest
 * and enforce its @FutureOrPresent date validation.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SlotGenerationValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void adminBulkGenerationRejectsPastDate() throws Exception {
        mockMvc.perform(post("/admin/slots/generate").with(csrf())
                .param("venueId", "1")
                .param("slotDate", "2020-01-01")
                .param("startHour", "9")
                .param("endHour", "10"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/slots?venueId=1&date=2020-01-01"))
            .andExpect(flash().attribute("errorMessage", "Slot date cannot be in the past"));
    }

    @Test
    @WithMockUser(username = "owner@example.com", roles = "OWNER")
    void ownerBulkGenerationRejectsPastDate() throws Exception {
        mockMvc.perform(post("/owner/venues/1/slots").with(csrf())
                .param("slotDate", "2020-01-01")
                .param("startHour", "9")
                .param("endHour", "10"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/owner/dashboard"))
            .andExpect(flash().attribute("errorMessage", "Slot date cannot be in the past"));
    }
}

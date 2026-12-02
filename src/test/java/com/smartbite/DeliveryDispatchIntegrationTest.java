package com.smartbite;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbite.dispatch.entity.Delivery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DeliveryDispatchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "dispatch", roles = {"DELIVERY_COORDINATOR"})
    void testDispatchDashboardAccessAndData() throws Exception {
        // 1. Coordinator Dashboard HTML
        mockMvc.perform(get("/dispatch"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Delivery Dashboard")))
                .andExpect(content().string(containsString("Delivery Assignments")))
                .andExpect(content().string(containsString("Available Riders")));

        // 2. Fetch all riders (must include Nimal and Kamal from reference)
        mockMvc.perform(get("/api/riders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.name == 'Nimal')]").exists())
                .andExpect(jsonPath("$[?(@.name == 'Kamal')]").exists());

        // 3. Fetch all deliveries (must contain deliveries with orderId and riderId)
        mockMvc.perform(get("/api/deliveries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$[0].orderId").exists());

        // 4. Fetch specific delivery by ID
        mockMvc.perform(get("/api/deliveries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(100));

        // 5. Update delivery status via PATCH
        mockMvc.perform(patch("/api/deliveries/2/status").param("status", "Picked Up"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.status").value("PICKED_UP"));

        // 6. Update delivery via PUT
        Delivery updatePayload = new Delivery();
        updatePayload.setStatus("Delivered");
        updatePayload.setDeliveryAddress("Colombo 05");

        mockMvc.perform(put("/api/deliveries/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.status").value("DELIVERED"));

        // Reset back to PICKED_UP to match default screenshot
        mockMvc.perform(patch("/api/deliveries/2/status").param("status", "Picked Up"))
                .andExpect(status().isOk());
    }

    @Test
    void testPublicNotificationPagesAndApi() throws Exception {
        // Customer notifications page is public
        mockMvc.perform(get("/customer-notifications.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Customer Notifications")));

        // Rider notifications page is public
        mockMvc.perform(get("/rider-notifications.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rider Notifications")));

        // Customer query notifications for Order 100
        mockMvc.perform(get("/api/notifications/order/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // Rider query notifications for Rider 2 (Nimal)
        mockMvc.perform(get("/api/notifications/rider/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}

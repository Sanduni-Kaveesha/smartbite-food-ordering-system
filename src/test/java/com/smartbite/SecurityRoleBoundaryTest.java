package com.smartbite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityRoleBoundaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testPublicMenuAllowedForAnonymous() throws Exception {
        mockMvc.perform(get("/menu"))
                .andExpect(status().isOk());
    }

    @Test
    void testAdminEndpointsDeniedForAnonymous() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void testAdminEndpointsDeniedForCustomer() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"SYSTEM_ADMIN"})
    void testAdminEndpointsAllowedForSystemAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenEndpointsAllowedForKitchenSupervisor() throws Exception {
        mockMvc.perform(get("/kitchen"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenApiOrdersAllowedForKitchenSupervisor() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenApiStatsAllowedForKitchenSupervisor() throws Exception {
        mockMvc.perform(get("/api/orders/stats"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "inventory", roles = {"INVENTORY_MANAGER"})
    void testInventoryEndpointsAllowedForInventoryManager() throws Exception {
        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk());
    }
}

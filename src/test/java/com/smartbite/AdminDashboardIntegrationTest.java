package com.smartbite;

import com.smartbite.auth.entity.Role;
import com.smartbite.auth.entity.User;
import com.smartbite.auth.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Verify sithupa_admin exists in database with SYSTEM_ADMIN role only")
    void testSithupaAdminRoleAssignment() {
        User user = userRepository.findByUsername("sithupa_admin")
                .or(() -> userRepository.findByEmail("admin@smartbite.com"))
                .orElse(null);

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("sithupa_admin");
        assertThat(user.getEmail()).isEqualTo("admin@smartbite.com");
        assertThat(user.getRoles()).hasSize(1);
        assertThat(user.getRoles()).extracting(Role::getName).containsExactly("SYSTEM_ADMIN");
    }

    @Test
    @DisplayName("sithupa_admin can access the Admin Dashboard view")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminDashboardViewAccessible() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/index"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attributeExists("roles"))
                .andExpect(model().attributeExists("settings"));
    }

    @Test
    @DisplayName("sithupa_admin can access Manage Users page")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminUsersViewAccessible() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    @DisplayName("sithupa_admin can access Manage Roles page")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminRolesViewAccessible() throws Exception {
        mockMvc.perform(get("/admin/roles"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/roles"))
                .andExpect(model().attributeExists("roles"))
                .andExpect(model().attributeExists("permissions"));
    }

    @Test
    @DisplayName("sithupa_admin can access System Settings page")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminSettingsViewAccessible() throws Exception {
        mockMvc.perform(get("/admin/settings"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/settings"))
                .andExpect(model().attributeExists("settings"));
    }

    @Test
    @DisplayName("sithupa_admin can access Reports page")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminReportsViewAccessible() throws Exception {
        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reports"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Users REST API")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminUsersRestApi() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Roles REST API")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminRolesRestApi() throws Exception {
        mockMvc.perform(get("/api/admin/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Permissions REST API")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminPermissionsRestApi() throws Exception {
        mockMvc.perform(get("/api/admin/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("sithupa_admin can query and update Admin Settings REST API")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminSettingsRestApi() throws Exception {
        mockMvc.perform(get("/api/admin/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[?(@.settingKey == 'PAYMENT_CURRENCY')].settingValue").value("LKR"))
                .andExpect(jsonPath("$.data[?(@.settingKey == 'TAX_PERCENTAGE')].settingValue").value("15"))
                .andExpect(jsonPath("$.data[?(@.settingKey == 'EMAIL_NOTIFICATIONS_ENABLED')].settingValue").value("true"))
                .andExpect(jsonPath("$.data[?(@.settingKey == 'SMS_NOTIFICATIONS_ENABLED')].settingValue").value("true"))
                .andExpect(jsonPath("$.data[?(@.settingKey == 'SESSION_TIMEOUT_MINUTES')].settingValue").value("30"))
                .andExpect(jsonPath("$.data[?(@.settingKey == 'MAX_LOGIN_ATTEMPTS')].settingValue").value("5"));

        // Test update Payment Setting
        mockMvc.perform(put("/api/admin/settings/PAYMENT_CURRENCY")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"USD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.settingValue").value("USD"));

        // Restore back to LKR
        mockMvc.perform(put("/api/admin/settings/PAYMENT_CURRENCY")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"LKR\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.settingValue").value("LKR"));

        // Test update Notification Setting
        mockMvc.perform(put("/api/admin/settings/EMAIL_NOTIFICATIONS_ENABLED")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"false\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.settingValue").value("false"));

        // Restore back to true
        mockMvc.perform(put("/api/admin/settings/EMAIL_NOTIFICATIONS_ENABLED")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"true\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.settingValue").value("true"));

        // Test update Security Setting
        mockMvc.perform(put("/api/admin/settings/SESSION_TIMEOUT_MINUTES")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"45\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.settingValue").value("45"));

        // Restore back to 30
        mockMvc.perform(put("/api/admin/settings/SESSION_TIMEOUT_MINUTES")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":\"30\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.settingValue").value("30"));
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Dashboard Stats REST API")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminDashboardStatsRestApi() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").isNumber())
                .andExpect(jsonPath("$.maintenanceMode").isString());
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Performance Metrics and Errors REST APIs")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminPerformanceRestApis() throws Exception {
        mockMvc.perform(get("/api/admin/performance/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMemoryMB").isNumber())
                .andExpect(jsonPath("$.usedMemoryMB").isNumber())
                .andExpect(jsonPath("$.uptimeSeconds").isNumber());

        mockMvc.perform(get("/api/admin/performance/errors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("sithupa_admin can query Admin Reports REST APIs")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testAdminReportsRestApis() throws Exception {
        mockMvc.perform(get("/api/admin/reports/role-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isMap());

        mockMvc.perform(get("/api/admin/reports/performance-health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.['Total Allocated Memory (MB)']").isNumber());
    }

    @Test
    @DisplayName("Non-admin customer user is strictly forbidden from Admin Dashboard and APIs")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void testCustomerDeniedFromAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/roles")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/roles")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/dashboard/stats")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/performance/metrics")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/reports/role-distribution")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Non-admin kitchen user is strictly forbidden from Admin Dashboard")
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenSupervisorDeniedFromAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Anonymous unauthenticated visitor is redirected to login")
    void testAnonymousRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Verify sithupa_admin can authenticate via /login form with password admin123")
    void testSithupaAdminFormLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "sithupa_admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("Verify sithupa_admin can authenticate via email admin@smartbite.com and password admin123")
    void testSithupaAdminEmailFormLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin@smartbite.com")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("Verify sithupa_admin can sign out via GET /logout and is redirected to /login?logout=true")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testSithupaAdminSignOutViaGet() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andExpect(cookie().maxAge("JSESSIONID", 0));
    }

    @Test
    @DisplayName("Verify sithupa_admin can sign out via POST /logout and is redirected to /login?logout=true")
    @WithMockUser(username = "sithupa_admin", roles = {"SYSTEM_ADMIN"})
    void testSithupaAdminSignOutViaPost() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andExpect(cookie().maxAge("JSESSIONID", 0));
    }

    @Test
    @DisplayName("Every user can see the menu and cart without logging in")
    void testAnonymousCanViewMenuAndCartWithoutLogin() throws Exception {
        mockMvc.perform(get("/menu")).andExpect(status().isOk());
        mockMvc.perform(get("/customer/menu")).andExpect(status().isOk());
        mockMvc.perform(get("/cart")).andExpect(status().isOk());
        mockMvc.perform(get("/customer/cart")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Without login customer cannot review or place an order and is redirected to login")
    void testAnonymousCannotPlaceOrderWithoutLogin() throws Exception {
        mockMvc.perform(get("/orders/review")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/customer/order/review")).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/orders/checkout").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/customer/order/confirm").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/customer/orders")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/orders/my-orders")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Unauthenticated users cannot access any operational dashboards without logging in")
    void testUnauthenticatedCannotAccessDashboards() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/kitchen")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/inventory")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/dispatch")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/rider/dashboard")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Staff and operational users authenticate with valid credentials into their respective dashboards")
    void testOperationalRolesFormLogin() throws Exception {
        // Manager
        mockMvc.perform(post("/login").with(csrf()).param("username", "manager").param("password", "manager123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        // Kitchen
        mockMvc.perform(post("/login").with(csrf()).param("username", "kitchen").param("password", "kitchen123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kitchen"));

        // Inventory
        mockMvc.perform(post("/login").with(csrf()).param("username", "inventory").param("password", "inventory123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"));

        // Dispatch
        mockMvc.perform(post("/login").with(csrf()).param("username", "dispatch").param("password", "dispatch123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dispatch"));

        // Rider
        mockMvc.perform(post("/login").with(csrf()).param("username", "rider1").param("password", "rider123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/rider/dashboard"));

        // Customer
        mockMvc.perform(post("/login").with(csrf()).param("username", "customer").param("password", "customer123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/menu"));
    }

    @Test
    @DisplayName("Operational users can access their own dashboards but unauthorized users cannot")
    @WithMockUser(username = "kitchen_user", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenRoleAccess() throws Exception {
        mockMvc.perform(get("/kitchen")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/inventory")).andExpect(status().isForbidden());
    }
}

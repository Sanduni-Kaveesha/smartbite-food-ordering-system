package com.smartbite;

import com.smartbite.auth.entity.Role;
import com.smartbite.auth.entity.User;
import com.smartbite.auth.repository.UserRepository;
import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.repository.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerSignupAndLoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    @DisplayName("Signup page is publicly accessible")
    void testSignupPageAccessible() throws Exception {
        mockMvc.perform(get("/signup"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/signup"))
                .andExpect(model().attributeExists("signupRequest"));
    }

    @Test
    @DisplayName("Customer signs up: Customer and User accounts created in DB, redirects to /login")
    void testCustomerSignupCreatesAccountsAndRedirects() throws Exception {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        String email = "testcustomer" + uniqueSuffix + "@example.com";
        String password = "CustomerPass123";
        String name = "Test Customer " + uniqueSuffix;
        String phone = "077" + uniqueSuffix.substring(Math.max(0, uniqueSuffix.length() - 7));
        String address = "No 100, Test Street, Colombo";

        // 1. Submit signup form
        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", name)
                        .param("email", email)
                        .param("password", password)
                        .param("confirmPassword", password)
                        .param("phoneNumber", phone)
                        .param("address", address))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("successMessage"))
                .andExpect(flash().attribute("registeredEmail", email));

        // 2. Verify User entity is created in DB
        User user = userRepository.findByEmail(email).orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getIsActive()).isTrue();
        assertThat(user.getRoles()).extracting(Role::getName).contains("ROLE_CUSTOMER");

        // 3. Verify Customer entity is created in DB and linked to User
        Customer customer = customerRepository.findByEmail(email).orElse(null);
        assertThat(customer).isNotNull();
        assertThat(customer.getName()).isEqualTo(name);
        assertThat(customer.getPhoneNumber()).isEqualTo(phone);
        assertThat(customer.getAddress()).isEqualTo(address);
        assertThat(customer.getUser()).isNotNull();
        assertThat(customer.getUser().getId()).isEqualTo(user.getId());

        // 4. Log in as the newly created customer using EMAIL
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/menu"));

        // 5. Log in as the newly created customer using USERNAME
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", user.getUsername())
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/menu"));
    }

    @Test
    @DisplayName("Logged-in customer can access /menu and see menu items")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void testCustomerCanAccessMenu() throws Exception {
        mockMvc.perform(get("/menu"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/menu"))
                .andExpect(model().attributeExists("categories"))
                .andExpect(model().attributeExists("menuItems"));
    }

    @Test
    @DisplayName("Customer cannot access admin or operational dashboards")
    @WithMockUser(username = "customer", roles = {"CUSTOMER"})
    void testCustomerCannotAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/kitchen"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Password mismatch during signup keeps user on signup page with error")
    void testSignupPasswordMismatch() throws Exception {
        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Mismatched Pass")
                        .param("email", "mismatch@example.com")
                        .param("password", "Pass12345")
                        .param("confirmPassword", "DifferentPass123")
                        .param("phoneNumber", "0771112233")
                        .param("address", "Colombo"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer/signup"))
                .andExpect(model().attributeHasFieldErrors("signupRequest", "confirmPassword"));
    }
}

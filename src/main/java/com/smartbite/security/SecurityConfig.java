package com.smartbite.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationSuccessHandler successHandler;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          CustomAuthenticationSuccessHandler successHandler) {
        this.userDetailsService = userDetailsService;
        this.successHandler = successHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                // Disable CSRF for REST APIs, keep enabled for browser forms
                .ignoringRequestMatchers("/api/**")
            )
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // Manager Menu Management (declared FIRST - before public /menu/** rule)
                .requestMatchers(
                    "/menu/manage", "/menu/manage/**",
                    "/menu/customization", "/menu/customization/**"
                ).hasAnyAuthority("ROLE_RESTAURANT_MANAGER", "RESTAURANT_MANAGER", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Public Static Resources & Web Pages (Browsing menu, viewing items, adding to session cart)
                .requestMatchers(
                    "/", "/menu", "/menu/**", "/customer/menu", "/customer/menu/**",
                    "/cart", "/cart/**", "/customer/cart", "/customer/cart/**",
                    "/login", "/signup",
                    "/css/**", "/js/**", "/images/**", "/assets/**", "/error/**",
                    "/customer-notifications.html", "/rider-notifications.html", "/test-delivery.html",
                    "/api/notifications/order/**", "/api/notifications/rider/**",
                    "/api/staff/notifications/**", "/api/staff-notifications/**",
                    "/api/auth/**"
                ).permitAll()

                // Customer Protected Endpoints (Checkout, Order Review, Order Placement, History, Profile)
                .requestMatchers(
                    "/orders", "/orders/**",
                    "/customer/order", "/customer/order/**",
                    "/customer/orders", "/customer/orders/**",
                    "/checkout", "/checkout/**",
                    "/profile", "/profile/**"
                ).authenticated()

                // Cross-department Department Alerts (Kitchen, Delivery, Inventory, Manager)
                .requestMatchers("/api/alerts", "/api/alerts/**").authenticated()

                // Restaurant Operations & Manager Endpoints
                .requestMatchers(
                    "/dashboard", "/dashboard/**", "/manage/**", "/hours/**", "/reports/**",
                    "/staff/**", "/api/staff-notifications/**",
                    "/api/restaurant/**"
                ).hasAnyAuthority("ROLE_RESTAURANT_MANAGER", "RESTAURANT_MANAGER", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Kitchen & Order Management Endpoints
                .requestMatchers("/kitchen", "/kitchen/**", "/api/kitchen/**", "/api/orders", "/api/orders/**")
                .hasAnyAuthority("ROLE_KITCHEN_SUPERVISOR", "KITCHEN_SUPERVISOR", "ROLE_RESTAURANT_MANAGER", "RESTAURANT_MANAGER", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Inventory Endpoints
                .requestMatchers("/inventory", "/inventory/**", "/api/inventory/**")
                .hasAnyAuthority("ROLE_INVENTORY_MANAGER", "INVENTORY_MANAGER", "ROLE_RESTAURANT_MANAGER", "RESTAURANT_MANAGER", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Dispatch & Delivery Coordinator Endpoints
                .requestMatchers("/dispatch", "/dispatch/**", "/api/deliveries/**", "/api/riders/**", "/api/notifications/**")
                .hasAnyAuthority("ROLE_DELIVERY_COORDINATOR", "DELIVERY_COORDINATOR", "ROLE_RESTAURANT_MANAGER", "RESTAURANT_MANAGER", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Rider Specific Endpoints
                .requestMatchers("/rider", "/rider/**", "/rider-dashboard.html")
                .hasAnyAuthority("ROLE_RIDER", "RIDER", "ROLE_DELIVERY_COORDINATOR", "DELIVERY_COORDINATOR", "ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // System Administrator Endpoints
                .requestMatchers(
                    "/admin", "/admin/**", "/api/admin/**",
                    "/index.html", "/users.html", "/roles.html", "/settings.html", "/reports.html"
                ).hasAnyAuthority("ROLE_SYSTEM_ADMIN", "SYSTEM_ADMIN")

                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(successHandler)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            );

        return http.build();
    }
}

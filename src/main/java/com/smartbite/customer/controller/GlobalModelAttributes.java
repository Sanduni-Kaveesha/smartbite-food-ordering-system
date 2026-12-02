package com.smartbite.customer.controller;

import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.service.CartService;
import com.smartbite.customer.service.CartSummary;
import com.smartbite.customer.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;
    private final CustomerService customerService;

    public GlobalModelAttributes(CartService cartService, CustomerService customerService) {
        this.cartService = cartService;
        this.customerService = customerService;
    }

    @ModelAttribute("cartSummary")
    public CartSummary cartSummary(HttpSession session) {
        return cartService.getSummary(session);
    }

    @ModelAttribute("currentCustomer")
    public Customer currentCustomer(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return customerService.findByEmail(authentication.getName()).orElse(null);
        }
        return null;
    }
}

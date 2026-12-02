package com.smartbite.customer.controller;

import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.service.CustomerService;
import com.smartbite.customer.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final CustomerService customerService;
    private final LocationService locationService;

    public ProfileController(CustomerService customerService, LocationService locationService) {
        this.customerService = customerService;
        this.locationService = locationService;
    }

    @GetMapping
    public String viewProfile(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        Customer customer = customerService.findByEmail(principal.getName()).orElse(null);
        model.addAttribute("customer", customer);
        return "customer/profile";
    }

    @GetMapping("/edit")
    public String editProfile(Principal principal, Model model) {
        if (principal == null) return "redirect:/login";
        Customer customer = customerService.findByEmail(principal.getName()).orElse(null);
        model.addAttribute("customer", customer);
        model.addAttribute("defaultLat", customer != null && customer.getLatitude() != null ? customer.getLatitude() : locationService.getDefaultLatitude());
        model.addAttribute("defaultLng", customer != null && customer.getLongitude() != null ? customer.getLongitude() : locationService.getDefaultLongitude());
        return "customer/profile-edit";
    }

    @PostMapping("/edit")
    public String saveProfile(@RequestParam("name") String name,
                              @RequestParam("phoneNumber") String phoneNumber,
                              @RequestParam("address") String address,
                              @RequestParam(value = "latitude", required = false) Double latitude,
                              @RequestParam(value = "longitude", required = false) Double longitude,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";
        Customer customer = customerService.findByEmail(principal.getName()).orElse(null);
        if (customer != null) {
            customerService.updateProfile(customer.getId(), name, phoneNumber, address, latitude, longitude);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        }
        return "redirect:/profile";
    }
}

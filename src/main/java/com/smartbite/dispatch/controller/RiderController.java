package com.smartbite.dispatch.controller;

import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.service.DeliveryService;
import com.smartbite.dispatch.service.RiderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/rider")
public class RiderController {

    private final DeliveryService deliveryService;
    private final RiderService riderService;

    public RiderController(DeliveryService deliveryService, RiderService riderService) {
        this.deliveryService = deliveryService;
        this.riderService = riderService;
    }

    @GetMapping("/dashboard")
    public String riderDashboard(Principal principal, Model model) {
        // Find rider by username or default to first rider
        Rider rider = riderService.getAllRiders().stream().findFirst().orElse(null);
        model.addAttribute("rider", rider);
        if (rider != null) {
            model.addAttribute("activeDeliveries", deliveryService.getActiveDeliveriesForRider(rider.getId()));
            model.addAttribute("pastDeliveries", deliveryService.getDeliveriesForRider(rider.getId()));
        }
        return "dispatch/rider-dashboard";
    }

    @PostMapping("/deliveries/{id}/status")
    public String updateDeliveryStatus(@PathVariable Long id,
                                       @RequestParam("status") String status,
                                       RedirectAttributes redirectAttributes) {
        deliveryService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Status updated to " + status);
        return "redirect:/rider/dashboard";
    }

    @PostMapping("/toggle-availability")
    public String toggleAvailability(@RequestParam("riderId") Long riderId, RedirectAttributes redirectAttributes) {
        Rider rider = riderService.toggleAvailability(riderId);
        redirectAttributes.addFlashAttribute("successMessage", "Availability set to: " + (rider.isAvailable() ? "Online / Available" : "Offline"));
        return "redirect:/rider/dashboard";
    }
}

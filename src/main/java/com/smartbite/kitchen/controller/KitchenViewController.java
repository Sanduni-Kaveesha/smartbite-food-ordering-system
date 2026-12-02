package com.smartbite.kitchen.controller;

import com.smartbite.kitchen.service.KitchenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/kitchen")
public class KitchenViewController {

    private final KitchenService kitchenService;

    public KitchenViewController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping
    public String kitchenDashboard(Model model, Principal principal) {
        String supervisorName = "Shali Kulathunga";
        if (principal != null && principal.getName() != null && !principal.getName().isBlank()) {
            if (!principal.getName().equalsIgnoreCase("kitchen")) {
                supervisorName = principal.getName();
            }
        }
        model.addAttribute("supervisorName", supervisorName);
        model.addAttribute("supervisorShift", "Shift: Evening Shift (02:00 PM - 10:00 PM)");
        model.addAttribute("kitchenOrders", kitchenService.getKitchenQueue());
        model.addAllAttributes(kitchenService.getKitchenStats());
        return "kitchen/dashboard";
    }

    @PostMapping("/orders/{id}/advance")
    public String advanceOrderStatus(@PathVariable Long id,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        String chef = principal != null ? principal.getName() : "Kitchen Chef";
        kitchenService.advanceStatus(id, chef);
        redirectAttributes.addFlashAttribute("successMessage", "Kitchen order progressed.");
        return "redirect:/kitchen";
    }
}

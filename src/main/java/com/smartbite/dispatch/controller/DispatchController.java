package com.smartbite.dispatch.controller;

import com.smartbite.dispatch.service.DeliveryService;
import com.smartbite.dispatch.service.RiderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dispatch")
public class DispatchController {

    private final DeliveryService deliveryService;
    private final RiderService riderService;

    public DispatchController(DeliveryService deliveryService, RiderService riderService) {
        this.deliveryService = deliveryService;
        this.riderService = riderService;
    }

    @GetMapping
    public String dispatchBoard(Model model) {
        model.addAttribute("deliveries", deliveryService.getAllDeliveries());
        model.addAttribute("pendingDeliveries", deliveryService.getDeliveriesByStatus("PENDING"));
        model.addAttribute("assignedDeliveries", deliveryService.getDeliveriesByStatus("ASSIGNED"));
        model.addAttribute("inTransitDeliveries", deliveryService.getDeliveriesByStatus("PICKED_UP"));
        model.addAttribute("riders", riderService.getAllRiders());
        model.addAttribute("availableRiders", riderService.getAvailableRiders());
        return "dispatch/index";
    }

    @PostMapping("/assign")
    public String assignDelivery(@RequestParam("deliveryId") Long deliveryId,
                                 @RequestParam("riderId") Long riderId,
                                 RedirectAttributes redirectAttributes) {
        deliveryService.assignRider(deliveryId, riderId);
        redirectAttributes.addFlashAttribute("successMessage", "Rider assigned to delivery.");
        return "redirect:/dispatch";
    }

    @PostMapping("/status/{id}")
    public String updateDeliveryStatus(@PathVariable Long id,
                                       @RequestParam("status") String status,
                                       RedirectAttributes redirectAttributes) {
        deliveryService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Delivery status updated to " + status);
        return "redirect:/dispatch";
    }
}

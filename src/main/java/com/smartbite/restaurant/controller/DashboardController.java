package com.smartbite.restaurant.controller;

import com.smartbite.admin.entity.SystemSetting;
import com.smartbite.admin.repository.SystemSettingRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.restaurant.dto.ActivityFeedItem;
import com.smartbite.restaurant.dto.DashboardStats;
import com.smartbite.restaurant.dto.DelayedOrderView;
import com.smartbite.restaurant.dto.StaffAssignmentView;
import com.smartbite.restaurant.entity.DepartmentAlert;
import com.smartbite.restaurant.entity.RestaurantStatus;
import com.smartbite.restaurant.service.DashboardService;
import com.smartbite.restaurant.service.DepartmentAlertService;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.service.StaffService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final DepartmentAlertService alertService;
    private final OrderRepository orderRepository;
    private final StaffService staffService;
    private final SystemSettingRepository settingRepository;

    public DashboardController(DashboardService dashboardService,
                               DepartmentAlertService alertService,
                               OrderRepository orderRepository,
                               StaffService staffService,
                               SystemSettingRepository settingRepository) {
        this.dashboardService = dashboardService;
        this.alertService = alertService;
        this.orderRepository = orderRepository;
        this.staffService = staffService;
        this.settingRepository = settingRepository;
    }

    // ── Main Dashboard ──────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        // Stats DTO → ${stats}
        DashboardStats stats = dashboardService.getDashboardStats();
        model.addAttribute("stats", stats);

        // Active orders table → ${activeOrders}
        List<Order> activeOrders = dashboardService.getActiveOrders();
        model.addAttribute("activeOrders", activeOrders);

        // Delayed order views for notification bell → ${delayedOrders}
        List<DelayedOrderView> delayedOrders = dashboardService.getDelayedOrderViews();
        model.addAttribute("delayedOrders", delayedOrders);

        // Pending (unresolved/unacknowledged) department alerts → ${pendingAlerts}
        List<DepartmentAlert> pendingAlerts = alertService.getPendingAlerts();
        model.addAttribute("pendingAlerts", pendingAlerts);

        // Live Activity Feed → ${activityFeed}
        List<ActivityFeedItem> activityFeed = dashboardService.getActivityFeed();
        model.addAttribute("activityFeed", activityFeed);

        // Restaurant status for header badge and modal → ${restaurantStatus}
        RestaurantStatus restaurantStatus = getRestaurantStatus();
        model.addAttribute("restaurantStatus", restaurantStatus);

        // Available staff for the reassignment modal → ${availableStaff}
        List<StaffAssignmentView> availableStaff = dashboardService.getAvailableStaff();
        model.addAttribute("availableStaff", availableStaff);

        // Current date/time for the date capsule → ${currentDateTime}
        model.addAttribute("currentDateTime", LocalDateTime.now());

        return "restaurant/dashboard";
    }

    // ── Change Restaurant Status ─────────────────────────────────────────────
    @PostMapping("/dashboard/status")
    public String changeStatus(@RequestParam("status") String status,
                               @RequestParam(value = "reason", required = false) String reason,
                               @RequestParam(value = "expectedReopening", required = false) String expectedReopening,
                               RedirectAttributes redirectAttributes) {
        try {
            RestaurantStatus newStatus = RestaurantStatus.valueOf(status.toUpperCase());
            SystemSetting setting = settingRepository.findBySettingKey("RESTAURANT_STATUS")
                    .orElse(new SystemSetting("RESTAURANT_STATUS", "OPEN", "Current restaurant open/closed status"));
            setting.setSettingValue(newStatus.name());
            settingRepository.save(setting);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Restaurant status updated to: " + newStatus.name().replace('_', ' '));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid status: " + status);
        }
        return "redirect:/dashboard";
    }

    // ── Reassign Delayed Order ───────────────────────────────────────────────
    @PostMapping("/dashboard/reassign")
    public String reassignOrder(@RequestParam("orderId") Long orderId,
                                @RequestParam("staffId") Long staffId,
                                @RequestParam(value = "reason", required = false) String reason,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId).orElse(null);
            Staff staff = staffService.getStaffById(staffId);
            if (order != null && staff != null) {
                order.setAssignedStaff(staff);
                // Extend estimated completion time by 12 mins grace period
                order.setEstimatedCompletionTime(LocalDateTime.now().plusMinutes(12));
                orderRepository.save(order);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Staff successfully reassigned. Order " + order.getOrderNumber() + " has been assigned to " + staff.getFullName() + " with active grace period.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Order or staff member not found.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reassign staff: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    // ── Send Alert to Section Head ───────────────────────────────────────────
    @PostMapping("/dashboard/alert/send")
    public String sendAlert(@RequestParam(value = "department", defaultValue = "Kitchen") String department,
                            @RequestParam(value = "supervisorName", required = false) String supervisorName,
                            @RequestParam(value = "orderId", required = false) String orderIdStr,
                            @RequestParam(value = "orderNumber", required = false) String orderNumber,
                            @RequestParam(value = "priority", defaultValue = "URGENT") String priority,
                            @RequestParam("message") String message,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        try {
            String sender = auth != null ? auth.getName() : "Restaurant Operations Manager";

            Long parsedOrderId = null;
            if (orderIdStr != null && !orderIdStr.trim().isEmpty()) {
                try {
                    parsedOrderId = Long.parseLong(orderIdStr.trim());
                } catch (NumberFormatException ignored) {}
            }

            String supRole = switch (department.toLowerCase()) {
                case "kitchen" -> "Kitchen Supervisor";
                case "delivery" -> "Delivery Ride Coordinator";
                case "inventory" -> "Inventory Manager";
                default -> "Section Head";
            };

            String resolvedSupervisor = supervisorName;
            if (resolvedSupervisor == null || resolvedSupervisor.trim().isEmpty()) {
                resolvedSupervisor = switch (department.toLowerCase()) {
                    case "kitchen" -> "Prasad Gunasekara";
                    case "delivery" -> "Nilufar Rasheed";
                    case "inventory" -> "Chamara Weerasinghe";
                    default -> "Section Head";
                };
            }

            DepartmentAlert alert = alertService.sendAlert(
                    parsedOrderId,
                    orderNumber != null && !orderNumber.isBlank() ? orderNumber : null,
                    department,
                    supRole,
                    resolvedSupervisor,
                    priority,
                    message,
                    sender
            );

            redirectAttributes.addFlashAttribute("successMessage",
                    "🚨 Alert dispatched to " + department + " section head (" + resolvedSupervisor + ")!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to dispatch alert: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    // ── Acknowledge Alert ─────────────────────────────────────────────────────
    @PostMapping("/dashboard/alert/{id}/ack")
    public String acknowledgeAlert(@PathVariable Long id,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        String by = auth != null ? auth.getName() : "Restaurant Operations Manager";
        alertService.acknowledgeAlert(id, by);
        redirectAttributes.addFlashAttribute("successMessage", "Alert #" + id + " marked as acknowledged.");
        return "redirect:/dashboard";
    }

    // ── AJAX Live Data Endpoints ─────────────────────────────────────────────
    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public DashboardStats getDashboardStatsApi() {
        return dashboardService.getDashboardStats();
    }

    @GetMapping("/api/dashboard/delayed")
    @ResponseBody
    public List<DelayedOrderView> getDelayedOrdersApi() {
        return dashboardService.getDelayedOrderViews();
    }

    // ── Helper: read restaurant status from system_settings ──────────────────
    private RestaurantStatus getRestaurantStatus() {
        return settingRepository.findBySettingKey("RESTAURANT_STATUS")
                .map(s -> {
                    try { return RestaurantStatus.valueOf(s.getSettingValue()); }
                    catch (IllegalArgumentException e) { return RestaurantStatus.OPEN; }
                })
                .orElse(RestaurantStatus.OPEN);
    }
}

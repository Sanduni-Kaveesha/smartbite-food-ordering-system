package com.smartbite.restaurant.controller;

import com.smartbite.restaurant.entity.DepartmentAlert;
import com.smartbite.restaurant.service.DepartmentAlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class DepartmentAlertRestController {

    private final DepartmentAlertService alertService;

    public DepartmentAlertRestController(DepartmentAlertService alertService) {
        this.alertService = alertService;
    }

    public static class SendAlertRequest {
        private Long orderId;
        private String orderNumber;
        private String department;
        private String supervisorRole;
        private String supervisorName;
        private String priority;
        private String message;
        private String senderName;

        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }

        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }

        public String getSupervisorRole() { return supervisorRole; }
        public void setSupervisorRole(String supervisorRole) { this.supervisorRole = supervisorRole; }

        public String getSupervisorName() { return supervisorName; }
        public void setSupervisorName(String supervisorName) { this.supervisorName = supervisorName; }

        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getSenderName() { return senderName; }
        public void setSenderName(String senderName) { this.senderName = senderName; }
    }

    /**
     * Dispatch an urgent alert to a section head (Kitchen Supervisor, etc.)
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendAlert(@RequestBody SendAlertRequest req) {
        DepartmentAlert saved = alertService.sendAlert(
                req.getOrderId(),
                req.getOrderNumber(),
                req.getDepartment(),
                req.getSupervisorRole(),
                req.getSupervisorName(),
                req.getPriority(),
                req.getMessage(),
                req.getSenderName() != null ? req.getSenderName() : "Restaurant Operations Manager"
        );

        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("alertId", saved.getId());
        res.put("message", "Alert dispatched successfully to " + saved.getDepartment() + " section head.");
        res.put("alert", saved);
        return ResponseEntity.ok(res);
    }

    /**
     * Get all pending unacknowledged alerts across all departments.
     */
    @GetMapping({"/pending", ""})
    public ResponseEntity<List<DepartmentAlert>> getPendingAlerts() {
        return ResponseEntity.ok(alertService.getPendingAlerts());
    }

    /**
     * Get pending alerts for a specific department (e.g. Kitchen, Delivery, Inventory, Floor).
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<List<DepartmentAlert>> getDepartmentAlerts(@PathVariable String department) {
        return ResponseEntity.ok(alertService.getPendingAlertsByDepartment(department));
    }

    /**
     * Acknowledge an alert to silence the blinking/sound alert.
     */
    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<Map<String, Object>> acknowledgeAlert(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Section Head") String acknowledgedBy) {

        boolean ok = alertService.acknowledgeAlert(id, acknowledgedBy);
        Map<String, Object> res = new HashMap<>();
        res.put("success", ok);
        res.put("message", ok ? "Alert acknowledged." : "Alert not found.");
        return ResponseEntity.ok(res);
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<Map<String, Object>> resolveAlertLegacy(@PathVariable Long id) {
        return acknowledgeAlert(id, "Manager");
    }

    /**
     * Get recent alerts history.
     */
    @GetMapping("/recent")
    public ResponseEntity<List<DepartmentAlert>> getRecentAlerts() {
        return ResponseEntity.ok(alertService.getRecentAlerts());
    }
}

package com.smartbite.restaurant.controller;

import com.smartbite.common.response.ApiResponse;
import com.smartbite.dispatch.entity.Notification;
import com.smartbite.dispatch.service.NotificationService;
import com.smartbite.restaurant.entity.StaffNotification;
import com.smartbite.restaurant.service.StaffNotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class StaffNotificationRestController {

    private final StaffNotificationService notificationService;
    private final NotificationService dispatchNotificationService;

    public StaffNotificationRestController(StaffNotificationService notificationService,
                                           NotificationService dispatchNotificationService) {
        this.notificationService = notificationService;
        this.dispatchNotificationService = dispatchNotificationService;
    }

    @GetMapping("/api/staff-notifications")
    public ResponseEntity<ApiResponse<List<StaffNotification>>> getNotifications() {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getRecentNotifications()));
    }

    @PostMapping("/api/staff-notifications")
    public ResponseEntity<ApiResponse<StaffNotification>> broadcast(@RequestParam("title") String title,
                                                                    @RequestParam("message") String message,
                                                                    @RequestParam(value = "targetRole", defaultValue = "ALL") String targetRole) {
        return ResponseEntity.ok(ApiResponse.ok("Notification sent", notificationService.broadcast(title, message, targetRole)));
    }

    /**
     * Polled by delayed.html Bangle status bar:
     * fetch('/api/staff/notifications/order/' + orderId + '/status')
     */
    @GetMapping({"/api/staff/notifications/order/{orderId}/status", "/api/staff-notifications/order/{orderId}/status"})
    public ResponseEntity<List<Notification>> getOrderNotificationStatus(@PathVariable Long orderId) {
        List<Notification> list = dispatchNotificationService.getNotificationsByOrderId(orderId);
        return ResponseEntity.ok(list != null ? list : List.of());
    }
}

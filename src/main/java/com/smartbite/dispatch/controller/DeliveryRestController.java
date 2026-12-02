package com.smartbite.dispatch.controller;

import com.smartbite.dispatch.entity.Delivery;
import com.smartbite.dispatch.entity.Notification;
import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.service.DeliveryService;
import com.smartbite.dispatch.service.NotificationService;
import com.smartbite.dispatch.service.RiderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DeliveryRestController {

    private final DeliveryService deliveryService;
    private final RiderService riderService;
    private final NotificationService notificationService;

    public DeliveryRestController(DeliveryService deliveryService,
                                  RiderService riderService,
                                  NotificationService notificationService) {
        this.deliveryService = deliveryService;
        this.riderService = riderService;
        this.notificationService = notificationService;
    }

    // ==================== DELIVERIES ====================

    @GetMapping("/deliveries")
    public List<Delivery> getDeliveries() {
        return deliveryService.getAllDeliveries();
    }

    @GetMapping("/deliveries/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryService.getDeliveryById(id));
    }

    @PostMapping("/deliveries")
    public ResponseEntity<Delivery> createDelivery(@RequestBody Delivery delivery) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deliveryService.createDelivery(delivery));
    }

    @PutMapping("/deliveries/{id}")
    public ResponseEntity<Delivery> updateDelivery(@PathVariable Long id, @RequestBody Delivery delivery) {
        return ResponseEntity.ok(deliveryService.updateDelivery(id, delivery));
    }

    @DeleteMapping("/deliveries/{id}")
    public ResponseEntity<Void> deleteDelivery(@PathVariable Long id) {
        deliveryService.deleteDelivery(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/deliveries/{id}/assign")
    public ResponseEntity<Delivery> assignRider(@PathVariable Long id, @RequestParam("riderId") Long riderId) {
        return ResponseEntity.ok(deliveryService.assignRider(id, riderId));
    }

    @PatchMapping("/deliveries/{id}/status")
    public ResponseEntity<Delivery> updateStatus(@PathVariable Long id, @RequestParam("status") String status) {
        return ResponseEntity.ok(deliveryService.updateStatus(id, status));
    }

    // ==================== RIDERS ====================

    @GetMapping("/riders")
    public List<Rider> getRiders() {
        return riderService.getAllRiders();
    }

    @GetMapping("/riders/{id}")
    public ResponseEntity<Rider> getRiderById(@PathVariable Long id) {
        return ResponseEntity.ok(riderService.getRiderById(id));
    }

    @PostMapping("/riders")
    public ResponseEntity<Rider> createRider(@RequestBody Rider rider) {
        return ResponseEntity.status(HttpStatus.CREATED).body(riderService.createRider(rider));
    }

    @PutMapping("/riders/{id}")
    public ResponseEntity<Rider> updateRider(@PathVariable Long id, @RequestBody Rider rider) {
        return ResponseEntity.ok(riderService.updateRider(id, rider));
    }

    @DeleteMapping("/riders/{id}")
    public ResponseEntity<Void> deleteRider(@PathVariable Long id) {
        riderService.deleteRider(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/riders/{id}/availability")
    public ResponseEntity<Rider> toggleRider(@PathVariable Long id) {
        return ResponseEntity.ok(riderService.toggleAvailability(id));
    }

    // ==================== NOTIFICATIONS ====================

    @GetMapping("/notifications")
    public List<Notification> getNotifications(@RequestParam(value = "email", required = false) String email) {
        if (email != null && !email.isBlank()) {
            return notificationService.getNotificationsForUser(email);
        }
        return notificationService.getAllNotifications();
    }

    @GetMapping("/notifications/order/{orderId}")
    public List<Notification> getNotificationsByOrderId(@PathVariable Long orderId) {
        return notificationService.getNotificationsByOrderId(orderId);
    }

    @GetMapping("/notifications/rider/{riderId}")
    public List<Notification> getNotificationsByRiderId(@PathVariable Long riderId) {
        return notificationService.getNotificationsByRiderId(riderId);
    }
}

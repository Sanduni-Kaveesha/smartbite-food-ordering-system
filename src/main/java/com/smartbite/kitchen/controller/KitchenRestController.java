package com.smartbite.kitchen.controller;

import com.smartbite.common.response.ApiResponse;
import com.smartbite.kitchen.service.KitchenService;
import com.smartbite.order.entity.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kitchen")
public class KitchenRestController {

    private final KitchenService kitchenService;

    public KitchenRestController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<Order>>> getQueue() {
        return ResponseEntity.ok(ApiResponse.ok(kitchenService.getKitchenQueue()));
    }

    @PatchMapping("/orders/{id}/advance")
    public ResponseEntity<ApiResponse<Order>> advanceStatus(@PathVariable Long id, Principal principal) {
        String chef = principal != null ? principal.getName() : "Kitchen Chef";
        return ResponseEntity.ok(ApiResponse.ok("Order status updated", kitchenService.advanceStatus(id, chef)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok(kitchenService.getKitchenStats()));
    }
}

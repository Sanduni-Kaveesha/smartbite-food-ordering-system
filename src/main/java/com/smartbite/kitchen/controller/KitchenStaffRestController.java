package com.smartbite.kitchen.controller;

import com.smartbite.kitchen.dto.*;
import com.smartbite.kitchen.service.KitchenStaffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kitchen")
public class KitchenStaffRestController {

    private final KitchenStaffService kitchenStaffService;

    public KitchenStaffRestController(KitchenStaffService kitchenStaffService) {
        this.kitchenStaffService = kitchenStaffService;
    }

    // ── 1. READ: List five kitchen staff members ─────────────────────────────
    @GetMapping("/staff")
    public ResponseEntity<List<KitchenStaffMemberDto>> getKitchenStaff() {
        return ResponseEntity.ok(kitchenStaffService.getKitchenStaffMembers());
    }

    // ── 2. READ: Aggregate stats for staff dashboard ──────────────────────────
    @GetMapping("/staff/stats")
    public ResponseEntity<Map<String, Object>> getStaffStats() {
        return ResponseEntity.ok(kitchenStaffService.getStaffManagementStats());
    }

    // ── 3. READ: Monitor tasks and staff assignments ─────────────────────────
    @GetMapping("/tasks")
    public ResponseEntity<List<KitchenTaskResponse>> getAllTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long staffId) {
        return ResponseEntity.ok(kitchenStaffService.getAllTasks(status, category, staffId));
    }

    // ── 4. CREATE: Assign staff to preparation task by food category ─────────
    @PostMapping("/tasks")
    public ResponseEntity<KitchenTaskResponse> createTask(@Valid @RequestBody CreateKitchenTaskRequest request,
                                                          Principal principal) {
        String supervisor = principal != null ? principal.getName() : "Shali Kulathunga";
        KitchenTaskResponse created = kitchenStaffService.createTask(request, supervisor);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── 5. UPDATE: Update preparation and task status or reassign staff ──────
    @RequestMapping(value = "/tasks/{id}", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<KitchenTaskResponse> updateTask(@PathVariable Long id,
                                                          @RequestBody UpdateKitchenTaskRequest request,
                                                          Principal principal) {
        String supervisor = principal != null ? principal.getName() : "Shali Kulathunga";
        KitchenTaskResponse updated = kitchenStaffService.updateTask(id, request, supervisor);
        return ResponseEntity.ok(updated);
    }

    // ── 6. DELETE: Remove/cancel incorrect staff assignment (safe from order) ─
    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Principal principal) {
        String supervisor = principal != null ? principal.getName() : "Shali Kulathunga";
        kitchenStaffService.deleteTask(id, supervisor);
        return ResponseEntity.noContent().build();
    }
}

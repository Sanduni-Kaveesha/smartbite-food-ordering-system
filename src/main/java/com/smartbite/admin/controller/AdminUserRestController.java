package com.smartbite.admin.controller;

import com.smartbite.admin.service.AdminUserService;
import com.smartbite.auth.entity.User;
import com.smartbite.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserRestController {

    private final AdminUserService userService;

    public AdminUserRestController(AdminUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsers()));
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<User>> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("User status updated", userService.toggleUserStatus(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String username = body != null ? body.get("username") : null;
        return ResponseEntity.ok(ApiResponse.ok("User updated", userService.updateUser(id, username)));
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<ApiResponse<User>> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        return ResponseEntity.ok(ApiResponse.ok("Roles updated", userService.assignUserRoles(id, roleIds)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted successfully", "OK"));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @RequestParam(value = "newPassword", required = false) String paramPassword) {
        String newPassword = (body != null && body.containsKey("newPassword")) ? body.get("newPassword") : paramPassword;
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Password cannot be empty"));
        }
        userService.resetPassword(id, newPassword);
        return ResponseEntity.ok(ApiResponse.ok("Password reset successfully", "OK"));
    }
}

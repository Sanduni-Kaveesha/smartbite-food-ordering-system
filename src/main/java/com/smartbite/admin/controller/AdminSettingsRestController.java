package com.smartbite.admin.controller;

import com.smartbite.admin.entity.SystemSetting;
import com.smartbite.admin.service.AdminSettingsService;
import com.smartbite.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/settings")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class AdminSettingsRestController {

    private final AdminSettingsService settingsService;

    public AdminSettingsRestController(AdminSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SystemSetting>>> getAllSettings() {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.getAllSettings()));
    }

    @PutMapping("/{key}")
    public ResponseEntity<ApiResponse<SystemSetting>> updateSetting(
            @PathVariable String key,
            @RequestBody(required = false) Map<String, Object> body,
            @RequestParam(value = "value", required = false) String paramValue) {
        String val = (body != null && body.containsKey("value")) ? String.valueOf(body.get("value")) : paramValue;
        if (val == null || val.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Setting value cannot be empty."));
        }
        SystemSetting updated = settingsService.updateSetting(key, val);
        return ResponseEntity.ok(ApiResponse.ok("Setting updated successfully", updated));
    }
}

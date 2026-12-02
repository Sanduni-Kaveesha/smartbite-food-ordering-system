package com.smartbite.admin.controller;

import com.smartbite.admin.entity.SystemSetting;
import com.smartbite.admin.repository.SystemSettingRepository;
import com.smartbite.auth.repository.UserRepository;
import com.smartbite.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class AdminDashboardRestController {

    private final UserRepository userRepository;
    private final SystemSettingRepository settingRepository;

    public AdminDashboardRestController(UserRepository userRepository, SystemSettingRepository settingRepository) {
        this.userRepository = userRepository;
        this.settingRepository = settingRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        stats.put("totalUsers", totalUsers);

        String deliveryFee = settingRepository.findBySettingKey("DELIVERY_FEE")
                .map(SystemSetting::getSettingValue)
                .orElse("Not Set");
        stats.put("deliveryFee", deliveryFee);

        String maintenanceMode = settingRepository.findBySettingKey("MAINTENANCE_MODE")
                .map(SystemSetting::getSettingValue)
                .orElse("false");
        stats.put("maintenanceMode", maintenanceMode);

        // Include ApiResponse compatible wrapper attributes
        stats.put("success", true);
        Map<String, Object> dataMap = new HashMap<>(stats);
        stats.put("data", dataMap);

        return ResponseEntity.ok(stats);
    }
}

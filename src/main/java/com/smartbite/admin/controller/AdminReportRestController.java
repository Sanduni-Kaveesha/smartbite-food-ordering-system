package com.smartbite.admin.controller;

import com.smartbite.auth.entity.User;
import com.smartbite.auth.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class AdminReportRestController {

    private final UserRepository userRepository;

    public AdminReportRestController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/role-distribution")
    public ResponseEntity<Map<String, Object>> getRoleDistributionReport() {
        List<User> users = userRepository.findAll();
        Map<String, Object> distribution = new HashMap<>();

        for (User user : users) {
            if (user.getRoles().isEmpty()) {
                long current = ((Number) distribution.getOrDefault("Unassigned (No Role)", 0L)).longValue();
                distribution.put("Unassigned (No Role)", current + 1L);
            } else {
                user.getRoles().forEach(role -> {
                    String roleName = role.getName();
                    long current = ((Number) distribution.getOrDefault(roleName, 0L)).longValue();
                    distribution.put(roleName, current + 1L);
                });
            }
        }
        return ResponseEntity.ok(distribution);
    }

    @GetMapping("/performance-health")
    public ResponseEntity<Map<String, Object>> getPerformanceHealthReport() {
        Map<String, Object> report = new HashMap<>();
        Runtime runtime = Runtime.getRuntime();
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();

        report.put("Available Logical Processors", runtime.availableProcessors());
        report.put("Total Allocated Memory (MB)", runtime.totalMemory() / (1024 * 1024));
        report.put("Current Free Memory (MB)", runtime.freeMemory() / (1024 * 1024));
        report.put("Current Used Memory (MB)", (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024));
        report.put("Server Uptime (Minutes)", (runtimeBean.getUptime() / 1000) / 60);
        report.put("Java Virtual Machine", runtimeBean.getVmName());

        return ResponseEntity.ok(report);
    }
}

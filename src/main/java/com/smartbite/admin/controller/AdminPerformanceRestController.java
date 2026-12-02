package com.smartbite.admin.controller;

import com.smartbite.admin.entity.SystemErrorLog;
import com.smartbite.admin.repository.SystemErrorLogRepository;
import com.smartbite.common.response.ApiResponse;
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
@RequestMapping("/api/admin/performance")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
public class AdminPerformanceRestController {

    private final SystemErrorLogRepository errorLogRepository;

    public AdminPerformanceRestController(SystemErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long usedMemory = Math.max(0, totalMemory - freeMemory);
        int percent = totalMemory > 0 ? (int) ((usedMemory * 100.0f) / totalMemory) : 0;

        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        long uptimeSeconds = runtimeBean.getUptime() / 1000;

        metrics.put("totalMemoryMB", totalMemory);
        metrics.put("usedMemoryMB", usedMemory);
        metrics.put("memoryUsagePercent", percent);
        metrics.put("uptimeSeconds", uptimeSeconds);

        // Include ApiResponse compatible wrapper
        metrics.put("success", true);
        Map<String, Object> dataMap = new HashMap<>(metrics);
        metrics.put("data", dataMap);

        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/errors")
    public ResponseEntity<ApiResponse<List<SystemErrorLog>>> getSystemErrors() {
        List<SystemErrorLog> logs = errorLogRepository.findTop50ByOrderByTimestampDesc();
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}

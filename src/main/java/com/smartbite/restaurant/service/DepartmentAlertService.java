package com.smartbite.restaurant.service;

import com.smartbite.restaurant.entity.DepartmentAlert;
import com.smartbite.restaurant.repository.DepartmentAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DepartmentAlertService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentAlertService.class);

    private final DepartmentAlertRepository alertRepository;

    public DepartmentAlertService(DepartmentAlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Transactional
    public DepartmentAlert sendAlert(Long orderId, String orderNumber, String department,
                                     String supervisorRole, String supervisorName,
                                     String priority, String message, String senderName) {
        DepartmentAlert alert = new DepartmentAlert(
                orderId,
                orderNumber,
                department,
                supervisorRole,
                supervisorName,
                priority,
                message,
                senderName
        );
        DepartmentAlert saved = alertRepository.save(alert);
        log.warn("🚨 [DEPARTMENT ALERT DISPATCHED] To: {} ({}) for Order: {} - Priority: {} - Message: {}",
                supervisorName, department, orderNumber, priority, message);
        return saved;
    }

    public List<DepartmentAlert> getPendingAlerts() {
        return alertRepository.findByAcknowledgedFalseOrderByCreatedAtDesc();
    }

    public List<DepartmentAlert> getPendingAlertsByDepartment(String department) {
        return alertRepository.findByDepartmentIgnoreCaseAndAcknowledgedFalseOrderByCreatedAtDesc(department);
    }

    public List<DepartmentAlert> getRecentAlerts() {
        return alertRepository.findTop15ByOrderByCreatedAtDesc();
    }

    @Transactional
    public boolean acknowledgeAlert(Long alertId, String acknowledgedBy) {
        return alertRepository.findById(alertId).map(alert -> {
            alert.setAcknowledged(true);
            alert.setResolved(true);
            alert.setAcknowledgedAt(LocalDateTime.now());
            alert.setAcknowledgedBy(acknowledgedBy != null ? acknowledgedBy : "Section Head");
            alertRepository.save(alert);
            log.info("✅ Alert #{} acknowledged by {}", alertId, acknowledgedBy);
            return true;
        }).orElse(false);
    }

    public long countPendingAlerts() {
        return alertRepository.countByAcknowledgedFalse();
    }

    // Legacy method compatibility
    public List<DepartmentAlert> getActiveAlerts() {
        return getPendingAlerts();
    }

    public List<DepartmentAlert> getDepartmentAlerts(String department) {
        return getPendingAlertsByDepartment(department);
    }

    @Transactional
    public DepartmentAlert createAlert(String title, String message, String department, String severity) {
        DepartmentAlert alert = new DepartmentAlert(title, message, department, severity);
        return alertRepository.save(alert);
    }

    @Transactional
    public DepartmentAlert save(DepartmentAlert alert) {
        return alertRepository.save(alert);
    }

    @Transactional
    public void resolveAlert(Long id) {
        acknowledgeAlert(id, "Manager");
    }
}

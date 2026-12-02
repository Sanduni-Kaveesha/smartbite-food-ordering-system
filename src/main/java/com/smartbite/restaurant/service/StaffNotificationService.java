package com.smartbite.restaurant.service;

import com.smartbite.restaurant.entity.StaffNotification;
import com.smartbite.restaurant.repository.StaffNotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffNotificationService {

    private final StaffNotificationRepository notificationRepository;

    public StaffNotificationService(StaffNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<StaffNotification> getRecentNotifications() {
        return notificationRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public List<StaffNotification> getNotificationsForRole(String role) {
        return notificationRepository.findByTargetRoleOrTargetRoleOrderByCreatedAtDesc(role, "ALL");
    }

    @Transactional
    public StaffNotification broadcast(String title, String message, String targetRole) {
        StaffNotification notif = new StaffNotification(title, message, targetRole);
        return notificationRepository.save(notif);
    }
}

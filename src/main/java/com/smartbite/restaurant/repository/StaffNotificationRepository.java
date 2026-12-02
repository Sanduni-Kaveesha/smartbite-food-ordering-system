package com.smartbite.restaurant.repository;

import com.smartbite.restaurant.entity.StaffNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffNotificationRepository extends JpaRepository<StaffNotification, Long> {
    List<StaffNotification> findTop20ByOrderByCreatedAtDesc();
    List<StaffNotification> findByTargetRoleOrTargetRoleOrderByCreatedAtDesc(String targetRole, String allRole);
}

package com.smartbite.dispatch.repository;

import com.smartbite.dispatch.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<Notification> findByOrderIdOrderByCreatedAtDesc(Long orderId);
    List<Notification> findByRiderIdOrderByCreatedAtDesc(Long riderId);
}

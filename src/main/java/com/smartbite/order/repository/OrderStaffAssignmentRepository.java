package com.smartbite.order.repository;

import com.smartbite.order.entity.OrderStaffAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderStaffAssignmentRepository extends JpaRepository<OrderStaffAssignment, Long> {
    List<OrderStaffAssignment> findByOrderId(Long orderId);
    List<OrderStaffAssignment> findByStaffId(Long staffId);
    List<OrderStaffAssignment> findByOrderIdOrderByAssignedAtAsc(Long orderId);
}


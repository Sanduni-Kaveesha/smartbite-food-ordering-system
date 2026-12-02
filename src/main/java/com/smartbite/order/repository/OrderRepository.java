package com.smartbite.order.repository;

import com.smartbite.order.entity.Order;
import com.smartbite.order.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByOrderReference(String orderReference);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Order> findByOrderStatus(OrderStatus orderStatus);

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByOrderStatusOrderByCreatedAtDesc(OrderStatus orderStatus);

    List<Order> findByOrderStatusInOrderByCreatedAtDesc(List<OrderStatus> statuses);

    @Query("SELECT o FROM Order o WHERE o.orderStatus NOT IN (com.smartbite.order.enums.OrderStatus.DELIVERED, com.smartbite.order.enums.OrderStatus.COMPLETED, com.smartbite.order.enums.OrderStatus.CANCELLED) ORDER BY o.createdAt ASC")
    List<Order> findActiveOrders();

    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate ORDER BY o.createdAt DESC")
    List<Order> findOrdersInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT o FROM Order o WHERE o.orderStatus IN (com.smartbite.order.enums.OrderStatus.CONFIRMED, com.smartbite.order.enums.OrderStatus.PREPARING) ORDER BY o.createdAt ASC")
    List<Order> findKitchenOrders();

    long countByOrderStatus(OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :since")
    long countOrdersSince(@Param("since") LocalDateTime since);
}

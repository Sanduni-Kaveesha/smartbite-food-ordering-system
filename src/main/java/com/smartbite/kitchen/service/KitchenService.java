package com.smartbite.kitchen.service;

import com.smartbite.order.entity.Order;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KitchenService {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public KitchenService(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    public List<Order> getKitchenQueue() {
        return orderRepository.findByOrderStatusInOrderByCreatedAtDesc(
                List.of(OrderStatus.CONFIRMED, OrderStatus.PREPARING, OrderStatus.READY)
        );
    }

    @Transactional
    public Order advanceStatus(Long orderId, String chefName) {
        Order order = orderService.getOrderById(orderId);
        if (order.getOrderStatus() == OrderStatus.CONFIRMED || order.getOrderStatus() == OrderStatus.NEW) {
            return orderService.updateOrderStatus(orderId, OrderStatus.PREPARING, chefName != null ? chefName : "Kitchen Chef");
        } else if (order.getOrderStatus() == OrderStatus.PREPARING) {
            return orderService.updateOrderStatus(orderId, OrderStatus.READY, chefName != null ? chefName : "Kitchen Chef");
        }
        return order;
    }

    public Map<String, Object> getKitchenStats() {
        Map<String, Object> stats = new HashMap<>();
        List<Order> activeOrders = getKitchenQueue();

        long preparing = activeOrders.stream().filter(o -> o.getOrderStatus() == OrderStatus.PREPARING).count();
        long ready = activeOrders.stream().filter(o -> o.getOrderStatus() == OrderStatus.READY).count();

        double avgPrepMinutes = activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.READY)
                .mapToLong(o -> Duration.between(o.getCreatedAt(), o.getUpdatedAt()).toMinutes())
                .average()
                .orElse(18.0);

        stats.put("totalActive", activeOrders.size());
        stats.put("preparingCount", preparing);
        stats.put("readyCount", ready);
        stats.put("avgPrepTimeMinutes", Math.round(avgPrepMinutes));

        return stats;
    }
}

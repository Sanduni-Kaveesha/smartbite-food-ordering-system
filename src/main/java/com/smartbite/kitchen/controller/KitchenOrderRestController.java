package com.smartbite.kitchen.controller;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.kitchen.dto.*;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.repository.MenuItemRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.enums.OrderType;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
public class KitchenOrderRestController {

    private static final Logger log = LoggerFactory.getLogger(KitchenOrderRestController.class);

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final MenuItemRepository menuItemRepository;

    public KitchenOrderRestController(OrderRepository orderRepository,
                                      OrderService orderService,
                                      MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.menuItemRepository = menuItemRepository;
    }

    // ── 1. GET /api/orders & /api/kitchen/orders ──────────────────────────────
    @GetMapping({"/api/orders", "/api/kitchen/orders"})
    @Transactional(readOnly = true)
    public ResponseEntity<List<KitchenOrderResponse>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {

        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
            final String filterUpper = status.toUpperCase();
            orders = orders.stream().filter(o -> {
                String kStatus = mapToKanbanStatus(o.getOrderStatus());
                return kStatus.equalsIgnoreCase(filterUpper) || o.getOrderStatus().name().equalsIgnoreCase(filterUpper);
            }).collect(Collectors.toList());
        }

        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            final String typeFilterLower = type.toLowerCase().replace("-", "").replace(" ", "").replace("_", "");
            orders = orders.stream().filter(o -> {
                String oType = o.getOrderType().name().toLowerCase().replace("_", "");
                return oType.contains(typeFilterLower) || typeFilterLower.contains(oType);
            }).collect(Collectors.toList());
        }

        List<KitchenOrderResponse> responses = orders.stream()
                .map(KitchenOrderResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // ── 2. GET /api/orders/stats & /api/kitchen/orders/stats ──────────────────
    @GetMapping({"/api/orders/stats", "/api/kitchen/orders/stats"})
    @Transactional(readOnly = true)
    public ResponseEntity<KitchenDashboardStatsResponse> getStats() {
        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDesc();

        long activeOrders = allOrders.stream()
                .filter(o -> o.getOrderStatus() != OrderStatus.COMPLETED 
                          && o.getOrderStatus() != OrderStatus.DELIVERED 
                          && o.getOrderStatus() != OrderStatus.CANCELLED)
                .count();

        List<Order> completedOrders = allOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED 
                          || o.getOrderStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.toList());

        long totalCompleted = completedOrders.size();

        LocalDate today = LocalDate.now();
        List<Order> completedTodayList = completedOrders.stream()
                .filter(o -> (o.getUpdatedAt() != null && o.getUpdatedAt().toLocalDate().isEqual(today))
                          || (o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().isEqual(today)))
                .collect(Collectors.toList());

        long completedToday = completedTodayList.size();

        List<Order> targetOrdersForAvg = !completedTodayList.isEmpty() ? completedTodayList : completedOrders;
        double avgPrepMins = targetOrdersForAvg.stream()
                .mapToLong(o -> {
                    LocalDateTime start = o.getCreatedAt();
                    LocalDateTime end = o.getUpdatedAt() != null ? o.getUpdatedAt() : o.getCreatedAt();
                    if (start == null || end == null) return 0;
                    return Math.max(0, Duration.between(start, end).toMinutes());
                })
                .filter(m -> m >= 0)
                .average()
                .orElse(0.0);

        long avgPrepTimeMinutes = Math.round(avgPrepMins);

        List<KitchenDashboardStatsResponse.RecentActivityItem> recentActivity = allOrders.stream()
                .limit(5)
                .map(o -> new KitchenDashboardStatsResponse.RecentActivityItem(
                        o.getId() != null ? o.getId().toString() : "",
                        o.getOrderNumber() != null ? o.getOrderNumber() : (o.getId() != null ? o.getId().toString() : ""),
                        mapToKanbanStatus(o.getOrderStatus())
                ))
                .collect(Collectors.toList());

        KitchenDashboardStatsResponse stats = new KitchenDashboardStatsResponse(
                activeOrders, completedToday, totalCompleted, avgPrepTimeMinutes, recentActivity
        );

        return ResponseEntity.ok(stats);
    }

    // ── 3. GET /api/orders/{id} & /api/kitchen/orders/{id} ────────────────────
    @GetMapping({"/api/orders/{id}", "/api/kitchen/orders/{id}"})
    @Transactional(readOnly = true)
    public ResponseEntity<KitchenOrderResponse> getOrderById(@PathVariable String id) {
        Order order = findOrder(id);
        return ResponseEntity.ok(KitchenOrderResponse.from(order));
    }

    // ── 4. POST /api/orders & /api/kitchen/orders ─────────────────────────────
    @PostMapping({"/api/orders", "/api/kitchen/orders"})
    @Transactional
    public ResponseEntity<KitchenOrderResponse> createOrder(@Valid @RequestBody CreateKitchenOrderRequest request,
                                                            Principal principal) {
        String actor = principal != null ? principal.getName() : "Kitchen Supervisor";

        Order order = new Order();
        String orderNum = request.getOrderNumber() != null ? request.getOrderNumber().trim() : ("#" + System.currentTimeMillis() % 10000);
        order.setOrderNumber(orderNum);
        order.setOrderReference("KB-" + System.currentTimeMillis());

        OrderType oType = OrderType.DINE_IN;
        if (request.getOrderType() != null) {
            String cleanType = request.getOrderType().toUpperCase().replace("-", "_");
            if (cleanType.contains("DELIVERY")) {
                oType = OrderType.DELIVERY;
            } else if (cleanType.contains("TAKEAWAY")) {
                oType = OrderType.TAKEAWAY;
            } else {
                oType = OrderType.DINE_IN;
            }
        }
        order.setOrderType(oType);

        if (request.getTableNumber() != null && !request.getTableNumber().isBlank()) {
            order.setTableNumber(request.getTableNumber().trim());
        }
        if (request.getCustomerName() != null && !request.getCustomerName().isBlank()) {
            order.setCustomerName(request.getCustomerName().trim());
        }
        if (request.getSpecialInstructions() != null && !request.getSpecialInstructions().isBlank()) {
            order.setSpecialInstructions(request.getSpecialInstructions().trim());
        }

        order.setOrderStatus(OrderStatus.NEW);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (CreateKitchenOrderRequest.ItemDto itemDto : request.getItems()) {
                if (itemDto.getItemName() == null || itemDto.getItemName().isBlank()) continue;
                String itemName = itemDto.getItemName().trim();
                int qty = itemDto.getQuantity() != null && itemDto.getQuantity() > 0 ? itemDto.getQuantity() : 1;

                MenuItem menuItem = menuItemRepository.findByName(itemName).orElse(null);
                BigDecimal price = menuItem != null ? menuItem.getPrice() : BigDecimal.ZERO;

                OrderItem orderItem = new OrderItem(order, menuItem, itemName, qty, price, itemDto.getCustomization());
                order.addOrderItem(orderItem);
                total = total.add(orderItem.getSubtotal());
            }
        }
        order.setTotalAmount(total);

        order.addStatusHistory(OrderStatus.NEW, actor);
        Order saved = orderRepository.save(order);

        log.info("Kitchen order created: id={}, orderNumber={}", saved.getId(), saved.getOrderNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(KitchenOrderResponse.from(saved));
    }

    // ── 5. PATCH & PUT /api/orders/{id} ───────────────────────────────────────
    @RequestMapping(value = {"/api/orders/{id}", "/api/kitchen/orders/{id}"}, method = {RequestMethod.PATCH, RequestMethod.PUT})
    @Transactional
    public ResponseEntity<KitchenOrderResponse> updateOrder(@PathVariable String id,
                                                            @RequestBody UpdateKitchenOrderRequest request,
                                                            Principal principal) {
        String actor = principal != null ? principal.getName() : "Kitchen Supervisor";
        Order order = findOrder(id);

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String targetStatus = request.getStatus().toUpperCase();
            OrderStatus newStatus = null;
            if (targetStatus.equals("PREPARING")) {
                newStatus = OrderStatus.PREPARING;
            } else if (targetStatus.equals("READY")) {
                newStatus = OrderStatus.READY;
            } else if (targetStatus.equals("COMPLETED")) {
                newStatus = OrderStatus.COMPLETED;
            } else if (targetStatus.equals("CANCELLED")) {
                newStatus = OrderStatus.CANCELLED;
            } else if (targetStatus.equals("NEW")) {
                newStatus = OrderStatus.NEW;
            }

            if (newStatus != null && newStatus != order.getOrderStatus()) {
                order = orderService.updateOrderStatus(order.getId(), newStatus, actor);
            }
        }

        if (request.getOrderType() != null && !request.getOrderType().isBlank()) {
            String cleanType = request.getOrderType().toUpperCase().replace("-", "_");
            if (cleanType.contains("DELIVERY")) {
                order.setOrderType(OrderType.DELIVERY);
            } else if (cleanType.contains("TAKEAWAY")) {
                order.setOrderType(OrderType.TAKEAWAY);
            } else {
                order.setOrderType(OrderType.DINE_IN);
            }
        }
        if (request.getTableNumber() != null) {
            order.setTableNumber(request.getTableNumber().trim());
        }
        if (request.getCustomerName() != null) {
            order.setCustomerName(request.getCustomerName().trim());
        }
        if (request.getSpecialInstructions() != null) {
            order.setSpecialInstructions(request.getSpecialInstructions().trim());
        }

        // If items are specified, replace them
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            order.getOrderItems().clear();
            BigDecimal total = BigDecimal.ZERO;
            for (CreateKitchenOrderRequest.ItemDto itemDto : request.getItems()) {
                if (itemDto.getItemName() == null || itemDto.getItemName().isBlank()) continue;
                String itemName = itemDto.getItemName().trim();
                int qty = itemDto.getQuantity() != null && itemDto.getQuantity() > 0 ? itemDto.getQuantity() : 1;
                MenuItem menuItem = menuItemRepository.findByName(itemName).orElse(null);
                BigDecimal price = menuItem != null ? menuItem.getPrice() : BigDecimal.ZERO;

                OrderItem orderItem = new OrderItem(order, menuItem, itemName, qty, price, itemDto.getCustomization());
                order.addOrderItem(orderItem);
                total = total.add(orderItem.getSubtotal());
            }
            order.setTotalAmount(total);
        }

        order.setUpdatedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);
        log.info("Kitchen order updated: id={}, status={}", saved.getId(), saved.getOrderStatus());
        return ResponseEntity.ok(KitchenOrderResponse.from(saved));
    }

    // ── 6. DELETE /api/orders/{id} ────────────────────────────────────────────
    @DeleteMapping({"/api/orders/{id}", "/api/kitchen/orders/{id}"})
    @Transactional
    public ResponseEntity<Void> deleteOrder(@PathVariable String id, Principal principal) {
        String actor = principal != null ? principal.getName() : "Kitchen Supervisor";
        Order order = findOrder(id);

        if (order.getOrderStatus() == OrderStatus.COMPLETED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            orderRepository.delete(order);
        } else {
            orderService.cancelOrder(order.getId(), "Deleted from kitchen board", actor);
        }
        return ResponseEntity.noContent().build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private Order findOrder(String idOrNumber) {
        if (idOrNumber == null || idOrNumber.isBlank()) {
            throw new ResourceNotFoundException("Order ID cannot be empty");
        }
        try {
            Long numericId = Long.parseLong(idOrNumber);
            Optional<Order> byId = orderRepository.findById(numericId);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (NumberFormatException ignored) {}

        return orderRepository.findByOrderNumber(idOrNumber)
                .or(() -> orderRepository.findByOrderReference(idOrNumber))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with identifier: " + idOrNumber));
    }

    private static String mapToKanbanStatus(OrderStatus status) {
        if (status == null) return "NEW";
        return switch (status) {
            case PREPARING -> "PREPARING";
            case READY, ASSIGNED_FOR_DELIVERY, OUT_FOR_DELIVERY -> "READY";
            case COMPLETED, DELIVERED -> "COMPLETED";
            case CANCELLED -> "CANCELLED";
            default -> "NEW";
        };
    }
}

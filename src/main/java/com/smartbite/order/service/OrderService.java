package com.smartbite.order.service;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.customer.entity.Customer;
import com.smartbite.dispatch.service.DeliveryService;
import com.smartbite.inventory.service.InventoryService;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.enums.OrderType;
import com.smartbite.order.repository.OrderItemRepository;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.repository.OrderStatusHistoryRepository;
import com.smartbite.payment.enums.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final InventoryService inventoryService;
    private final DeliveryService deliveryService;

    private static final AtomicLong ORDER_COUNTER = new AtomicLong(System.currentTimeMillis() % 1000000);

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        OrderStatusHistoryRepository statusHistoryRepository,
                        InventoryService inventoryService,
                        DeliveryService deliveryService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.inventoryService = inventoryService;
        this.deliveryService = deliveryService;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getActiveOrders() {
        return orderRepository.findActiveOrders();
    }

    public List<Order> getKitchenOrders() {
        return orderRepository.findKitchenOrders();
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
    }

    public Order getOrderByReference(String reference) {
        Order order = orderRepository.findByOrderReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with reference: " + reference));
        if (order.getOrderItems() != null) {
            order.getOrderItems().size();
        }
        return order;
    }

    @Transactional
    public Order createOrder(Customer customer,
                            OrderType orderType,
                            String tableNumber,
                            String deliveryAddress,
                            Double latitude,
                            Double longitude,
                            String specialInstructions,
                            List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("Cannot place an empty order.");
        }

        Order order = new Order();
        long nextNum = ORDER_COUNTER.incrementAndGet();
        order.setOrderNumber("#" + nextNum);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        order.setOrderReference(String.format("SB-%s-%04d", dateStr, nextNum % 10000));

        order.setCustomer(customer);
        if (customer != null) {
            order.setCustomerName(customer.getName());
            order.setCustomerPhone(customer.getPhoneNumber());
        }

        order.setOrderType(orderType != null ? orderType : OrderType.DELIVERY);
        order.setTableNumber(tableNumber);
        order.setDeliveryAddress(deliveryAddress);
        order.setDeliveryLatitude(latitude);
        order.setDeliveryLongitude(longitude);
        order.setSpecialInstructions(specialInstructions);
        order.setOrderStatus(OrderStatus.NEW);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setEstimatedCompletionTime(LocalDateTime.now().plusMinutes(35));

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
            order.addOrderItem(item);
        }
        order.setTotalAmount(total);

        order.addStatusHistory(OrderStatus.NEW, customer != null ? customer.getName() : "Customer");
        order = orderRepository.save(order);

        return order;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus, String changedBy) {
        Order order = getOrderById(orderId);
        order.setOrderStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        order.addStatusHistory(newStatus, changedBy);

        // When order moves to PREPARING (Kitchen accepts), deduct inventory ingredients
        if (newStatus == OrderStatus.PREPARING) {
            for (OrderItem item : order.getOrderItems()) {
                inventoryService.deductStockForMenuItem(item.getMenuItemName(), item.getQuantity());
            }
        }

        // When order is marked READY and is delivery type, dispatch ticket created
        if (newStatus == OrderStatus.READY && order.getOrderType() == OrderType.DELIVERY) {
            deliveryService.createDeliveryForOrder(order);
        }

        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId, String reason, String changedBy) {
        Order order = getOrderById(orderId);
        if (order.getOrderStatus() == OrderStatus.DELIVERED || order.getOrderStatus() == OrderStatus.COMPLETED) {
            throw new BusinessRuleException("Delivered or completed orders cannot be cancelled.");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        order.addStatusHistory(OrderStatus.CANCELLED, changedBy + ": " + reason);
        return orderRepository.save(order);
    }
}

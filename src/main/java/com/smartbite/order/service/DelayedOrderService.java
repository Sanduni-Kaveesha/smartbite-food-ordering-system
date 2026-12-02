package com.smartbite.order.service;

import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.entity.OrderStaffAssignment;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.repository.OrderStaffAssignmentRepository;
import com.smartbite.restaurant.dto.DelayedOrderView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DelayedOrderService {

    private final OrderRepository orderRepository;
    private final OrderStaffAssignmentRepository orderStaffAssignmentRepository;

    public DelayedOrderService(OrderRepository orderRepository,
                               OrderStaffAssignmentRepository orderStaffAssignmentRepository) {
        this.orderRepository = orderRepository;
        this.orderStaffAssignmentRepository = orderStaffAssignmentRepository;
    }

    /**
     * Raw entity list of delayed orders for domain services.
     */
    public List<Order> getDelayedOrders() {
        List<Order> activeOrders = orderRepository.findActiveOrders();
        List<Order> delayed = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Order order : activeOrders) {
            if (isOrderDelayed(order, now)) {
                delayed.add(order);
            }
        }
        return delayed;
    }

    /**
     * Rich view-model list populated for Delayed Orders page & dashboard alerts.
     */
    public List<DelayedOrderView> getDelayedOrderViews() {
        List<Order> activeOrders = orderRepository.findActiveOrders();
        List<DelayedOrderView> views = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Order order : activeOrders) {
            if (!isOrderDelayed(order, now)) {
                continue;
            }

            DelayedOrderView view = new DelayedOrderView();
            view.setOrderId(order.getId());
            view.setOrderNumber(order.getOrderNumber());
            view.setOrderType(order.getOrderType() != null ? order.getOrderType().name() : "DINE_IN");
            view.setTableNumber(order.getTableNumber());

            String customer = order.getCustomerName();
            if (customer == null && order.getCustomer() != null) {
                customer = order.getCustomer().getName();
            }
            view.setCustomerName(customer != null ? customer : "Walk-in");
            view.setTotalAmount(order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO);

            // Item names formatted e.g. "2x Chicken Kottu", "1x Mango Juice"
            List<String> itemNamesList = new ArrayList<>();
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    int qty = item.getQuantity() != null ? item.getQuantity() : 1;
                    String itemName = item.getMenuItemName() != null ? item.getMenuItemName() : "Item";
                    itemNamesList.add(qty > 1 ? qty + "x " + itemName : itemName);
                }
            }
            view.setItemNames(itemNamesList.toArray(new String[0]));

            // Current assigned staff
            if (order.getAssignedStaff() != null) {
                view.setCurrentStaffName(order.getAssignedStaff().getFullName());
                if (order.getAssignedStaff().getRole() != null) {
                    view.setCurrentStaffRole(order.getAssignedStaff().getRole().name().replace('_', ' '));
                } else {
                    view.setCurrentStaffRole("KITCHEN");
                }
            } else {
                view.setCurrentStaffName("Unassigned");
                view.setCurrentStaffRole("KITCHEN");
            }

            // Timing calculations
            LocalDateTime created = order.getCreatedAt() != null ? order.getCreatedAt() : now;
            long elapsed = Math.max(0, Duration.between(created, now).toMinutes());
            long expectedPrep = 25; // default 25 mins

            if (order.getEstimatedCompletionTime() != null) {
                long prepDiff = Duration.between(created, order.getEstimatedCompletionTime()).toMinutes();
                if (prepDiff > 0) {
                    expectedPrep = prepDiff;
                }
            }

            long delay = 0;
            if (order.getEstimatedCompletionTime() != null && now.isAfter(order.getEstimatedCompletionTime())) {
                delay = Duration.between(order.getEstimatedCompletionTime(), now).toMinutes();
            } else if (elapsed > expectedPrep) {
                delay = elapsed - expectedPrep;
            }
            if (delay < 0) delay = 0;

            view.setElapsedMinutes(elapsed);
            view.setExpectedPrepMinutes(expectedPrep);
            view.setDelayMinutes(delay);

            // Staff assignment chain
            List<DelayedOrderView.StaffChainStep> chain = new ArrayList<>();
            List<OrderStaffAssignment> assignments = orderStaffAssignmentRepository.findByOrderIdOrderByAssignedAtAsc(order.getId());
            if (!assignments.isEmpty()) {
                for (int i = 0; i < assignments.size(); i++) {
                    OrderStaffAssignment assign = assignments.get(i);
                    boolean isLast = (i == assignments.size() - 1);
                    boolean isCurrent = isLast;
                    if (order.getAssignedStaff() != null && assign.getStaff() != null) {
                        isCurrent = order.getAssignedStaff().getId().equals(assign.getStaff().getId());
                    }
                    String staffName = assign.getStaff() != null ? assign.getStaff().getFullName() : "Staff";
                    chain.add(new DelayedOrderView.StaffChainStep(
                            staffName,
                            assign.getAssignedAt(),
                            isCurrent,
                            assign.getRoleAtAssignment()
                    ));
                }
            } else if (order.getAssignedStaff() != null) {
                chain.add(new DelayedOrderView.StaffChainStep(
                        order.getAssignedStaff().getFullName(),
                        created,
                        true,
                        null
                ));
            }
            view.setStaffChain(chain);

            views.add(view);
        }

        return views;
    }

    private boolean isOrderDelayed(Order order, LocalDateTime now) {
        if (order.getEstimatedCompletionTime() != null && now.isAfter(order.getEstimatedCompletionTime())) {
            return true;
        }
        if (order.getCreatedAt() != null && Duration.between(order.getCreatedAt(), now).toMinutes() > 25) {
            return true;
        }
        return false;
    }
}

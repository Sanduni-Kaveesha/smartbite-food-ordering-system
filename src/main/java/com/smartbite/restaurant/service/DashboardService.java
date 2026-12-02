package com.smartbite.restaurant.service;

import com.smartbite.inventory.repository.InventoryRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderStatusHistory;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.repository.OrderStatusHistoryRepository;
import com.smartbite.payment.enums.PaymentStatus;
import com.smartbite.restaurant.dto.ActivityFeedItem;
import com.smartbite.restaurant.dto.DashboardStats;
import com.smartbite.restaurant.dto.DelayedOrderView;
import com.smartbite.restaurant.dto.StaffAssignmentView;
import com.smartbite.restaurant.entity.DepartmentAlert;
import com.smartbite.restaurant.repository.DepartmentAlertRepository;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.entity.StaffShift;
import com.smartbite.staff.enums.ShiftStatus;
import com.smartbite.staff.repository.StaffRepository;
import com.smartbite.staff.repository.StaffShiftRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import com.smartbite.order.service.DelayedOrderService;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final InventoryRepository inventoryRepository;
    private final StaffShiftRepository shiftRepository;
    private final StaffRepository staffRepository;
    private final DepartmentAlertRepository alertRepository;
    private final DelayedOrderService delayedOrderService;

    public DashboardService(OrderRepository orderRepository,
                            OrderStatusHistoryRepository statusHistoryRepository,
                            InventoryRepository inventoryRepository,
                            StaffShiftRepository shiftRepository,
                            StaffRepository staffRepository,
                            DepartmentAlertRepository alertRepository,
                            DelayedOrderService delayedOrderService) {
        this.orderRepository = orderRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.shiftRepository = shiftRepository;
        this.staffRepository = staffRepository;
        this.alertRepository = alertRepository;
        this.delayedOrderService = delayedOrderService;
    }



    // ────────────────────────────────────────────────────────────────────────
    // Main stats object (maps to ${stats} in the template)
    // ────────────────────────────────────────────────────────────────────────
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd   = LocalDate.now().atTime(LocalTime.MAX);

        List<Order> todayOrders  = orderRepository.findOrdersInDateRange(todayStart, todayEnd);
        List<Order> activeOrders = orderRepository.findActiveOrders();

        // ── Top KPIs ─────────────────────────────────────────────────────────
        stats.setOrdersToday(todayOrders.size());
        stats.setActiveOrders(activeOrders.size());

        stats.setPreparingOrders((int) activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.PREPARING).count());

        stats.setCompletedOrders((int) todayOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.COMPLETED
                          || o.getOrderStatus() == OrderStatus.DELIVERED).count());

        stats.setReadyOrders((int) activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.READY).count());

        BigDecimal revenue = todayOrders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setTodayRevenue(revenue);

        // Staff on duty count (used by header KPI card)
        int onDuty = shiftRepository.findByDateAndStatus(LocalDate.now(), ShiftStatus.ON_DUTY).size();
        stats.setStaffOnDuty(onDuty);

        // Average prep time (minutes) for completed orders today with known ETA
        double avgPrep = todayOrders.stream()
                .filter(o -> o.getEstimatedCompletionTime() != null
                          && (o.getOrderStatus() == OrderStatus.COMPLETED
                              || o.getOrderStatus() == OrderStatus.DELIVERED))
                .mapToLong(o -> Duration.between(o.getCreatedAt(), o.getEstimatedCompletionTime()).toMinutes())
                .filter(m -> m > 0)
                .average()
                .orElse(18.0);
        stats.setAvgPrepTime(Math.round(avgPrep * 10.0) / 10.0);

        // ── Kitchen ops ───────────────────────────────────────────────────────
        LocalDateTime now = LocalDateTime.now();
        stats.setKitchenWaiting((int) activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.NEW
                          || o.getOrderStatus() == OrderStatus.CONFIRMED).count());
        stats.setKitchenPreparing(stats.getPreparingOrders());
        stats.setKitchenReady(stats.getReadyOrders());

        List<DelayedOrderView> delayedViews = delayedOrderService.getDelayedOrderViews();
        int delayed = delayedViews.size();
        stats.setKitchenDelayed(delayed);

        // ── Cashier ops ───────────────────────────────────────────────────────
        stats.setCashierOrdersToday(todayOrders.size());
        stats.setCashierPaid((int) todayOrders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID).count());
        stats.setCashierPending((int) todayOrders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PENDING).count());

        // ── Delivery ops ──────────────────────────────────────────────────────
        stats.setDeliveryWaitingRider((int) activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.ASSIGNED_FOR_DELIVERY).count());
        stats.setDeliveryOutForDelivery((int) activeOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.OUT_FOR_DELIVERY).count());
        stats.setDeliveryDelivered((int) todayOrders.stream()
                .filter(o -> o.getOrderStatus() == OrderStatus.DELIVERED).count());

        // ── Staff ops ─────────────────────────────────────────────────────────
        List<?> todayShifts = shiftRepository.findByDate(LocalDate.now());
        stats.setStaffScheduled(todayShifts.size());
        stats.setStaffOnDutyCount(onDuty);
        stats.setStaffOnBreak(shiftRepository.findByDateAndStatus(LocalDate.now(), ShiftStatus.ON_BREAK).size());
        stats.setStaffAbsent(shiftRepository.findByDateAndStatus(LocalDate.now(), ShiftStatus.ABSENT).size());

        // ── Warning flags ─────────────────────────────────────────────────────
        stats.setHighOrderVolume(activeOrders.size() > 15);
        stats.setHasDelayedOrders(delayed > 0);
        stats.setDelayedOrderCount(delayed);

        return stats;
    }

    // ────────────────────────────────────────────────────────────────────────
    // Active orders for the orders table (maps to ${activeOrders})
    // ────────────────────────────────────────────────────────────────────────
    public List<Order> getActiveOrders() {
        return orderRepository.findActiveOrders();
    }

    // ────────────────────────────────────────────────────────────────────────
    // Delayed orders view-models (maps to ${delayedOrders} in the template)
    // ────────────────────────────────────────────────────────────────────────
    public List<DelayedOrderView> getDelayedOrderViews() {
        return delayedOrderService.getDelayedOrderViews();
    }

    // ────────────────────────────────────────────────────────────────────────
    // Pending (unresolved) department alerts (maps to ${pendingAlerts})
    // ────────────────────────────────────────────────────────────────────────
    public List<DepartmentAlert> getPendingAlerts() {
        return alertRepository.findByResolvedFalseOrderByCreatedAtDesc();
    }

    // ────────────────────────────────────────────────────────────────────────
    // Activity feed – last 20 status changes (maps to ${activityFeed})
    // ────────────────────────────────────────────────────────────────────────
    public List<ActivityFeedItem> getActivityFeed() {
        List<OrderStatusHistory> history = statusHistoryRepository.findTop20ByOrderByChangedAtDesc();
        List<ActivityFeedItem> feed = new ArrayList<>();
        for (OrderStatusHistory h : history) {
            String orderNumber = h.getOrder() != null ? h.getOrder().getOrderNumber() : "";
            feed.add(new ActivityFeedItem(h.getChangedAt(), orderNumber, h.getStatus()));
        }
        return feed;
    }

    // ────────────────────────────────────────────────────────────────────────
    // Available on-duty staff for the reassignment modal (maps to ${availableStaff})
    // ────────────────────────────────────────────────────────────────────────
    public List<StaffAssignmentView> getAvailableStaff() {
        List<StaffShift> onDutyShifts = shiftRepository.findByDateAndStatus(LocalDate.now(), ShiftStatus.ON_DUTY);
        List<StaffAssignmentView> views = new ArrayList<>();

        for (StaffShift shift : onDutyShifts) {
            Staff s = shift.getStaff();
            if (s == null || !s.isActive()) continue;

            // Count active orders assigned to this staff member
            long activeCount = orderRepository.findActiveOrders().stream()
                    .filter(o -> o.getAssignedStaff() != null && o.getAssignedStaff().getId().equals(s.getId()))
                    .count();

            String department = s.getRole() != null ? categoryFromRole(s.getRole().name()) : "General";
            String roleName   = s.getRole() != null ? s.getRole().name().replace('_', ' ') : "Staff";
            String station    = shift.getAssignedStation() != null ? shift.getAssignedStation() : "Floor";

            views.add(new StaffAssignmentView(s.getId(), s.getFullName(), department, roleName, station, (int) activeCount));
        }
        return views;
    }

    private String categoryFromRole(String roleName) {
        if (roleName == null) return "General";
        if (roleName.contains("KITCHEN"))   return "Kitchen";
        if (roleName.contains("DELIVERY") || roleName.contains("RIDER")) return "Delivery";
        if (roleName.contains("INVENTORY")) return "Inventory";
        if (roleName.contains("MANAGER"))   return "Management";
        return "Floor";
    }
}


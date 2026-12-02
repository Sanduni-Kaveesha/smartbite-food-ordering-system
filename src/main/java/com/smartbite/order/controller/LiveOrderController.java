package com.smartbite.order.controller;

import com.smartbite.order.entity.Order;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.enums.OrderType;
import com.smartbite.order.service.DelayedOrderService;
import com.smartbite.order.service.OrderService;
import com.smartbite.restaurant.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class LiveOrderController {

    private final OrderService orderService;
    private final DelayedOrderService delayedOrderService;
    private final DashboardService dashboardService;

    public LiveOrderController(OrderService orderService,
                               DelayedOrderService delayedOrderService,
                               DashboardService dashboardService) {
        this.orderService = orderService;
        this.delayedOrderService = delayedOrderService;
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/orders", "/manage/orders"})
    public String listLiveOrders(@RequestParam(value = "status", required = false) String status,
                                 @RequestParam(value = "type", required = false) String type,
                                 @RequestParam(value = "search", required = false) String search,
                                 Model model) {
        List<Order> orders = orderService.getActiveOrders();

        if (status != null && !status.isBlank()) {
            try {
                OrderStatus os = OrderStatus.valueOf(status.toUpperCase());
                orders = orders.stream().filter(o -> o.getOrderStatus() == os).collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {}
        }

        if (type != null && !type.isBlank()) {
            try {
                OrderType ot = OrderType.valueOf(type.toUpperCase());
                orders = orders.stream().filter(o -> o.getOrderType() == ot).collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {}
        }

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            orders = orders.stream().filter(o ->
                    (o.getOrderNumber() != null && o.getOrderNumber().toLowerCase().contains(q)) ||
                    (o.getCustomerName() != null && o.getCustomerName().toLowerCase().contains(q)) ||
                    (o.getTableNumber() != null && o.getTableNumber().toLowerCase().contains(q))
            ).collect(Collectors.toList());
        }

        model.addAttribute("orders", orders);
        model.addAttribute("currentDateTime", LocalDateTime.now());
        return "restaurant/orders/list";
    }

    @GetMapping({"/orders/delayed", "/manage/orders/delayed"})
    public String listDelayedOrders(Model model) {
        model.addAttribute("delayedOrders", delayedOrderService.getDelayedOrderViews());
        model.addAttribute("availableStaff", dashboardService.getAvailableStaff());
        model.addAttribute("currentDateTime", LocalDateTime.now());
        return "restaurant/orders/delayed";
    }

    @GetMapping({"/orders/detail/{id}", "/manage/orders/detail/{id}", "/orders/{id:[0-9]+}"})
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("currentDateTime", LocalDateTime.now());
        return "restaurant/orders/detail";
    }

    @PostMapping({"/orders/{id}/status", "/manage/orders/{id}/status"})
    public String updateStatus(@PathVariable Long id,
                               @RequestParam("status") OrderStatus newStatus,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        String actor = principal != null ? principal.getName() : "Restaurant Manager";
        orderService.updateOrderStatus(id, newStatus, actor);
        redirectAttributes.addFlashAttribute("successMessage", "Order status updated to " + newStatus.getLabel());
        return "redirect:/orders";
    }
}

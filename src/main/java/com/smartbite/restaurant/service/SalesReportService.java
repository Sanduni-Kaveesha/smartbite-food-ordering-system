package com.smartbite.restaurant.service;

import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.payment.enums.PaymentStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalesReportService {

    private final OrderRepository orderRepository;

    public SalesReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Map<String, Object> generateReport(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);

        List<Order> orders = orderRepository.findOrdersInDateRange(startDateTime, endDateTime);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalOrdersCount = orders.size();
        long paidOrdersCount = 0;
        Map<String, Integer> itemSales = new HashMap<>();

        for (Order o : orders) {
            if (o.getPaymentStatus() == PaymentStatus.PAID) {
                totalRevenue = totalRevenue.add(o.getTotalAmount());
                paidOrdersCount++;
            }
            if (o.getOrderItems() != null) {
                for (OrderItem item : o.getOrderItems()) {
                    itemSales.merge(item.getMenuItemName(), item.getQuantity(), Integer::sum);
                }
            }
        }

        Map<String, Object> report = new HashMap<>();
        report.put("startDate", start);
        report.put("endDate", end);
        report.put("totalRevenue", totalRevenue);
        report.put("totalOrders", totalOrdersCount);
        report.put("paidOrders", paidOrdersCount);
        report.put("itemSales", itemSales);
        report.put("orders", orders);

        return report;
    }
}

package com.smartbite;

import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.repository.CustomerRepository;
import com.smartbite.dispatch.entity.Delivery;
import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.repository.RiderRepository;
import com.smartbite.dispatch.service.DeliveryService;
import com.smartbite.kitchen.service.KitchenService;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.repository.MenuItemRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.enums.OrderType;
import com.smartbite.order.service.OrderService;
import com.smartbite.payment.entity.Payment;
import com.smartbite.payment.enums.PaymentStatus;
import com.smartbite.payment.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderFlowIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private KitchenService kitchenService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Test
    @Transactional
    void testCompleteCustomerOrderLifecycle() {
        // 1. Prepare Customer and Menu Item
        Customer customer = customerRepository.findAll().stream().findFirst().orElse(null);
        assertNotNull(customer, "Seeded demo customer should exist");

        MenuItem burger = menuItemRepository.findAll().stream()
                .filter(i -> i.getName().contains("Burger"))
                .findFirst()
                .orElse(null);
        assertNotNull(burger, "Seeded demo menu item should exist");

        // 2. Customer places order
        OrderItem item = new OrderItem();
        item.setMenuItem(burger);
        item.setMenuItemName(burger.getName());
        item.setQuantity(2);
        item.setUnitPrice(burger.getPrice());
        item.setSubtotal(burger.getPrice().multiply(BigDecimal.valueOf(2)));

        Order order = orderService.createOrder(
                customer,
                OrderType.DELIVERY,
                null,
                "No 10, Galle Road, Colombo",
                6.9271,
                79.8612,
                "Leave at doorstep",
                List.of(item)
        );

        assertNotNull(order.getId());
        assertEquals(OrderStatus.NEW, order.getOrderStatus());
        assertEquals(2, order.getOrderItems().get(0).getQuantity());

        // 3. Process payment via Strategy (e.g. CASH_ON_DELIVERY or PAYPAL)
        Payment payment = paymentService.processOrderPayment(order, "CASH_ON_DELIVERY");
        assertNotNull(payment);
        assertEquals(PaymentStatus.PENDING, payment.getStatus());

        // 4. Kitchen advances order to PREPARING
        Order prepOrder = kitchenService.advanceStatus(order.getId(), "Chef Sunil");
        assertEquals(OrderStatus.PREPARING, prepOrder.getOrderStatus());

        // 5. Kitchen advances order to READY (creates Delivery ticket)
        Order readyOrder = kitchenService.advanceStatus(order.getId(), "Chef Sunil");
        assertEquals(OrderStatus.READY, readyOrder.getOrderStatus());

        // 6. Dispatch assigns Rider
        Rider rider = riderRepository.findAll().stream().findFirst().orElse(null);
        assertNotNull(rider, "Seeded demo rider should exist");

        Delivery delivery = deliveryService.createDeliveryForOrder(readyOrder);
        assertNotNull(delivery);

        Delivery assignedDelivery = deliveryService.assignRider(delivery.getId(), rider.getId());
        assertEquals("ASSIGNED", assignedDelivery.getStatus());

        // 7. Rider picks up order
        Delivery pickedUp = deliveryService.updateStatus(delivery.getId(), "PICKED_UP");
        assertEquals("PICKED_UP", pickedUp.getStatus());

        // 8. Rider marks delivered
        Delivery delivered = deliveryService.updateStatus(delivery.getId(), "DELIVERED");
        assertEquals("DELIVERED", delivered.getStatus());

        Order finalOrder = orderService.getOrderById(order.getId());
        assertEquals(OrderStatus.DELIVERED, finalOrder.getOrderStatus());
    }

    @Test
    @Transactional
    void testCustomerOrderConfirmationDetails() {
        Customer customer = customerRepository.findAll().stream().findFirst().orElse(null);
        assertNotNull(customer);

        MenuItem burger = menuItemRepository.findAll().stream()
                .filter(i -> i.getName().contains("Burger"))
                .findFirst()
                .orElse(null);
        assertNotNull(burger);

        OrderItem item = new OrderItem();
        item.setMenuItem(burger);
        item.setMenuItemName(burger.getName());
        item.setQuantity(1);
        item.setUnitPrice(burger.getPrice());
        item.setSubtotal(burger.getPrice());
        item.setNotes("Extra Cheese");

        Order order = orderService.createOrder(
                customer,
                OrderType.DELIVERY,
                null,
                "Kaduwela Road (New Kandy Road), Kaduwela, Colombo District, Western Province, 10640, Sri Lanka",
                6.9319,
                79.9824,
                "Call before delivery",
                List.of(item)
        );

        Payment payment = paymentService.processOrderPayment(order, "CASH_ON_DELIVERY");
        assertNotNull(payment);

        // Fetch order by reference as done in orderConfirmation controller method
        Order confirmed = orderService.getOrderByReference(order.getOrderReference());
        assertNotNull(confirmed);
        assertTrue(confirmed.getOrderReference().matches("^SB-\\d{8}-\\d{4}$"));
        assertNotNull(confirmed.getOrderDate());
        assertEquals("PENDING", confirmed.getStatus());
        assertTrue(confirmed.hasDeliveryLocation());
        assertNotNull(confirmed.getPayment());
        assertEquals("Cash on Delivery", confirmed.getPayment().getPaymentMethod().getName());
        assertEquals(PaymentStatus.PENDING, confirmed.getPayment().getStatus());
        assertEquals(1, confirmed.getOrderItems().size());
        assertEquals(burger.getPrice(), confirmed.getTotalAmount());
    }
}

package com.smartbite.order.controller;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.service.CartLine;
import com.smartbite.customer.service.CartService;
import com.smartbite.customer.service.CartSummary;
import com.smartbite.customer.service.CustomerService;
import com.smartbite.order.dto.OrderRequest;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderItem;
import com.smartbite.order.enums.OrderType;
import com.smartbite.order.service.OrderService;
import com.smartbite.payment.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CustomerOrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final CustomerService customerService;
    private final PaymentService paymentService;

    public CustomerOrderController(OrderService orderService,
                                   CartService cartService,
                                   CustomerService customerService,
                                   PaymentService paymentService) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.customerService = customerService;
        this.paymentService = paymentService;
    }

    @GetMapping({"/orders/review", "/customer/order/review"})
    public String reviewOrder(HttpSession session, Principal principal, Model model) {
        CartSummary summary = cartService.getSummary(session);
        if (summary.isEmpty()) {
            return "redirect:/menu";
        }

        Customer customer = principal != null ? customerService.findByEmail(principal.getName()).orElse(null) : null;
        if (!model.containsAttribute("orderRequest")) {
            OrderRequest req = new OrderRequest();
            if (customer != null) {
                req.setDeliveryAddress(customer.getAddress());
                req.setDeliveryLatitude(customer.getLatitude());
                req.setDeliveryLongitude(customer.getLongitude());
            }
            req.setPaymentMethod("CASH_ON_DELIVERY");
            model.addAttribute("orderRequest", req);
        }

        model.addAttribute("summary", summary);
        model.addAttribute("lines", summary.getLines());
        model.addAttribute("total", summary.getTotal());
        model.addAttribute("customer", customer);
        model.addAttribute("paymentMethods", paymentService.getActivePaymentMethods());
        return "customer/order-review";
    }

    @PostMapping({"/orders/checkout", "/customer/order/confirm"})
    public String confirmOrder(@Valid @ModelAttribute("orderRequest") OrderRequest request,
                               BindingResult bindingResult,
                               HttpSession session,
                               Principal principal,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        CartSummary summary = cartService.getSummary(session);
        if (summary.isEmpty()) {
            return "redirect:/customer/menu";
        }

        if (bindingResult.hasErrors()) {
            Customer customer = principal != null ? customerService.findByEmail(principal.getName()).orElse(null) : null;
            model.addAttribute("summary", summary);
            model.addAttribute("lines", summary.getLines());
            model.addAttribute("total", summary.getTotal());
            model.addAttribute("customer", customer);
            model.addAttribute("paymentMethods", paymentService.getActivePaymentMethods());
            return "customer/order-review";
        }

        Customer customer = principal != null ? customerService.findByEmail(principal.getName()).orElse(null) : null;

        // Optionally update customer profile address if checked
        if (customer != null && request.isSaveToProfile()) {
            customerService.updateProfile(
                    customer.getId(),
                    customer.getName(),
                    customer.getPhoneNumber(),
                    request.getDeliveryAddress(),
                    request.getDeliveryLatitude(),
                    request.getDeliveryLongitude()
            );
        }

        List<OrderItem> items = new ArrayList<>();
        for (CartLine line : summary.getLines()) {
            OrderItem item = new OrderItem();
            item.setMenuItem(line.getMenuItem());
            item.setMenuItemName(line.getMenuItem().getName());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(line.getUnitPrice());
            item.setSubtotal(line.getSubtotal());
            item.setNotes(line.getCustomizationNotes());
            items.add(item);
        }

        try {
            Order order = orderService.createOrder(
                    customer,
                    OrderType.DELIVERY,
                    null,
                    request.getDeliveryAddress(),
                    request.getDeliveryLatitude(),
                    request.getDeliveryLongitude(),
                    null,
                    items
            );

            paymentService.processOrderPayment(order, request.getPaymentMethod());
            cartService.clearCart(session);

            return "redirect:/customer/order/confirmation/" + order.getOrderReference();
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/order/review";
        }
    }

    @GetMapping({"/orders/confirmation/{reference}", "/customer/order/confirmation/{reference}"})
    public String orderConfirmation(@PathVariable String reference, Model model) {
        Order order = orderService.getOrderByReference(reference);
        model.addAttribute("order", order);
        return "customer/order-confirmation";
    }

    @GetMapping({"/orders/my-orders", "/customer/orders"})
    public String orderHistory(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        Customer customer = customerService.findByEmail(principal.getName()).orElse(null);
        if (customer != null) {
            model.addAttribute("orders", orderService.getOrdersByCustomer(customer.getId()));
        } else {
            model.addAttribute("orders", List.of());
        }
        return "customer/order-history";
    }

    @GetMapping({"/orders/{reference:^(?!delayed$|detail$).*}", "/customer/order/{reference}"})
    public String orderDetail(@PathVariable String reference, Principal principal, Model model) {
        Order order = orderService.getOrderByReference(reference);
        model.addAttribute("order", order);
        return "order-confirmation";
    }
}

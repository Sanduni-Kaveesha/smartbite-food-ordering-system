package com.smartbite.dispatch.observer;

import com.smartbite.dispatch.entity.Delivery;
import com.smartbite.dispatch.entity.Notification;
import com.smartbite.dispatch.service.NotificationService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class NotificationObserver implements Observer {

    private final DeliveryStatusSubject subject;
    private final NotificationService notificationService;

    public NotificationObserver(DeliveryStatusSubject subject, NotificationService notificationService) {
        this.subject = subject;
        this.notificationService = notificationService;
    }

    @PostConstruct
    public void init() {
        subject.registerObserver(this);
    }

    @Override
    public void update(Delivery delivery) {
        if (delivery == null) {
            return;
        }

        Long orderId = delivery.getOrderId();
        String orderNum = orderId != null ? String.valueOf(orderId) : (delivery.getOrder() != null ? delivery.getOrder().getOrderNumber() : "N/A");

        String recipientEmail = "customer@example.com";
        if (delivery.getOrder() != null && delivery.getOrder().getCustomer() != null && delivery.getOrder().getCustomer().getEmail() != null) {
            recipientEmail = delivery.getOrder().getCustomer().getEmail();
        }

        String msg = String.format("Order %s status update: %s. Delivery Address: %s",
                orderNum,
                delivery.getStatus(),
                delivery.getDeliveryAddress() != null ? delivery.getDeliveryAddress() : "N/A");

        Notification custNotif = new Notification(recipientEmail, msg, orderId);
        custNotif.setStatus(delivery.getStatus());
        custNotif.setType("DELIVERY_UPDATE");
        if (delivery.getRider() != null) {
            custNotif.setRiderId(delivery.getRider().getId());
        }
        notificationService.save(custNotif);

        // Also notify rider if assigned
        if (delivery.getRider() != null) {
            String riderMsg = String.format("Delivery Assignment #%d for Order %s is now %s.",
                    delivery.getId(),
                    orderNum,
                    delivery.getStatus());
            Notification riderNotif = new Notification("rider_" + delivery.getRider().getId() + "@smartbite.lk", riderMsg, orderId);
            riderNotif.setRiderId(delivery.getRider().getId());
            riderNotif.setStatus(delivery.getStatus());
            riderNotif.setType("ASSIGNMENT_UPDATE");
            notificationService.save(riderNotif);
        }
    }
}

package com.smartbite.payment.strategy;

import com.smartbite.order.entity.Order;
import com.smartbite.payment.entity.PaymentMethod;
import com.smartbite.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PayPalPaymentStrategy implements PaymentStrategy {

    @Override
    public String getSupportedCode() {
        return "PAYPAL";
    }

    @Override
    public PaymentResult process(Order order, PaymentMethod paymentMethod) {
        // In demo sandbox mode: mark paid with transaction ID
        String ref = "PAYPAL-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        return PaymentResult.success(PaymentStatus.PAID, ref, "PayPal transaction completed successfully.");
    }
}

package com.smartbite.payment.strategy;

import com.smartbite.order.entity.Order;
import com.smartbite.payment.entity.PaymentMethod;
import com.smartbite.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CashOnDeliveryPaymentStrategy implements PaymentStrategy {

    @Override
    public String getSupportedCode() {
        return "CASH_ON_DELIVERY";
    }

    @Override
    public PaymentResult process(Order order, PaymentMethod paymentMethod) {
        String ref = "COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return PaymentResult.success(PaymentStatus.PENDING, ref, "Cash on delivery selected. Payment due upon arrival.");
    }
}

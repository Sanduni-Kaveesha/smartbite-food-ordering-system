package com.smartbite.payment.strategy;

import com.smartbite.order.entity.Order;
import com.smartbite.payment.entity.PaymentMethod;

public interface PaymentStrategy {
    String getSupportedCode();
    PaymentResult process(Order order, PaymentMethod paymentMethod);
}

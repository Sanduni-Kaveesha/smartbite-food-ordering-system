package com.smartbite.payment.strategy;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.order.entity.Order;
import com.smartbite.payment.entity.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentProcessor {

    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    public PaymentProcessor(List<PaymentStrategy> strategyList) {
        for (PaymentStrategy strategy : strategyList) {
            strategies.put(strategy.getSupportedCode().toUpperCase(), strategy);
        }
    }

    public PaymentResult processPayment(Order order, PaymentMethod paymentMethod) {
        if (paymentMethod == null || paymentMethod.getCode() == null) {
            throw new BusinessRuleException("A valid payment method must be selected.");
        }

        PaymentStrategy strategy = strategies.get(paymentMethod.getCode().toUpperCase());
        if (strategy == null) {
            throw new BusinessRuleException("Unsupported payment method: " + paymentMethod.getCode());
        }

        return strategy.process(order, paymentMethod);
    }
}

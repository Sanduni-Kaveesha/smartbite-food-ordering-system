package com.smartbite.payment.strategy;

import com.smartbite.order.entity.Order;
import com.smartbite.payment.entity.PaymentMethod;
import com.smartbite.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BankTransferPaymentStrategy implements PaymentStrategy {

    @Override
    public String getSupportedCode() {
        return "BANK_TRANSFER";
    }

    @Override
    public PaymentResult process(Order order, PaymentMethod paymentMethod) {
        String ref = "BANK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return PaymentResult.success(PaymentStatus.PENDING, ref, "Bank transfer order created. Please transfer to SmartBite Bank Acc.");
    }
}

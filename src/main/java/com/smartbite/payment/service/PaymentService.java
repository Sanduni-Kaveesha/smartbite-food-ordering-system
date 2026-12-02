package com.smartbite.payment.service;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.order.entity.Order;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.payment.entity.Payment;
import com.smartbite.payment.entity.PaymentMethod;
import com.smartbite.payment.enums.PaymentStatus;
import com.smartbite.payment.repository.PaymentMethodRepository;
import com.smartbite.payment.repository.PaymentRepository;
import com.smartbite.payment.strategy.PaymentProcessor;
import com.smartbite.payment.strategy.PaymentResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessor paymentProcessor;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentMethodRepository paymentMethodRepository,
                          PaymentRepository paymentRepository,
                          PaymentProcessor paymentProcessor,
                          OrderRepository orderRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentRepository = paymentRepository;
        this.paymentProcessor = paymentProcessor;
        this.orderRepository = orderRepository;
    }

    public List<PaymentMethod> getActivePaymentMethods() {
        return paymentMethodRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    public PaymentMethod getPaymentMethodByCode(String code) {
        return paymentMethodRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Payment method not found with code: " + code));
    }

    @Transactional
    public Payment processOrderPayment(Order order, String paymentMethodCode) {
        PaymentMethod method = getPaymentMethodByCode(paymentMethodCode);
        PaymentResult result = paymentProcessor.processPayment(order, method);

        if (!result.isSuccess()) {
            throw new BusinessRuleException("Payment processing failed: " + result.getMessage());
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(result.getStatus());
        payment.setTransactionReference(result.getTransactionReference());
        if (result.getStatus() == PaymentStatus.PAID) {
            payment.setPaidAt(LocalDateTime.now());
        }

        payment = paymentRepository.save(payment);

        order.attachPayment(payment);
        order.setPaymentStatus(result.getStatus());
        orderRepository.save(order);

        return payment;
    }

    @Transactional
    public Payment markPaymentCompleted(Long orderId, String transactionRef) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for order: " + orderId));
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        if (transactionRef != null) {
            payment.setTransactionReference(transactionRef);
        }
        payment = paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        return payment;
    }
}

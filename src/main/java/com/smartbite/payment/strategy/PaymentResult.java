package com.smartbite.payment.strategy;

import com.smartbite.payment.enums.PaymentStatus;

public class PaymentResult {

    private final boolean success;
    private final PaymentStatus status;
    private final String transactionReference;
    private final String message;

    public PaymentResult(boolean success, PaymentStatus status, String transactionReference, String message) {
        this.success = success;
        this.status = status;
        this.transactionReference = transactionReference;
        this.message = message;
    }

    public static PaymentResult success(PaymentStatus status, String transactionReference, String message) {
        return new PaymentResult(true, status, transactionReference, message);
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(false, PaymentStatus.FAILED, null, message);
    }

    public boolean isSuccess() { return success; }
    public PaymentStatus getStatus() { return status; }
    public String getTransactionReference() { return transactionReference; }
    public String getMessage() { return message; }
}

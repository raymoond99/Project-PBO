package com.eventify.eventify.service;

import com.eventify.eventify.enums.PaymentStatus;
import java.math.BigDecimal;

public class TransferPayment implements PaymentMethod {

    @Override
    public PaymentStatus processPayment(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentStatus.FAILED;
        }

        return PaymentStatus.SUCCESS;
    }
}
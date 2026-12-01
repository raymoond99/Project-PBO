package com.eventify.eventify.service;

import com.eventify.eventify.enums.PaymentStatus;
import java.math.BigDecimal;

public interface PaymentMethod {

    PaymentStatus processPayment(BigDecimal amount);

}
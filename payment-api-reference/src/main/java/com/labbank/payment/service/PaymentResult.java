package com.labbank.payment.service;

import com.labbank.payment.domain.Payment;
import java.math.BigDecimal;

public record PaymentResult(Payment payment, BigDecimal balanceAfter) {
}

package com.labbank.payment.api;

import com.labbank.payment.service.PaymentResult;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String referenceNumber,
        String billNumber,
        String sourceAccount,
        BigDecimal total,
        BigDecimal balanceAfter,
        Instant paidAt) {

    static PaymentResponse from(PaymentResult result) {
        return new PaymentResponse(
                result.payment().referenceNumber(),
                result.payment().billNumber(),
                result.payment().sourceAccount(),
                result.payment().total(),
                result.balanceAfter(),
                result.payment().paidAt());
    }
}

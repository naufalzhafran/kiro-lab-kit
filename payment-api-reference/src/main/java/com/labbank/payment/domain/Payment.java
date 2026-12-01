package com.labbank.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
        String referenceNumber,
        String inquiryId,
        String billNumber,
        String sourceAccount,
        BigDecimal total,
        Instant paidAt) {
}

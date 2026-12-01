package com.labbank.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Inquiry(
        String inquiryId,
        String billNumber,
        String biller,
        String customerName,
        BigDecimal amount,
        BigDecimal adminFee,
        BigDecimal total,
        Instant createdAt,
        Instant expiresAt) {
}

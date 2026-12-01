package com.labbank.va.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record VirtualAccount(
        String vaNumber,
        long customerId,
        String billerCode,
        String description,
        BigDecimal amount,
        VaStatus status,
        Instant createdAt,
        Instant expiresAt,
        Instant paidAt,
        String bankRef) {
}

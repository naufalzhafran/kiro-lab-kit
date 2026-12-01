package com.labbank.va.api;

import com.labbank.va.domain.VirtualAccount;
import java.math.BigDecimal;
import java.time.Instant;

public record VaResponse(
        String vaNumber,
        String billerCode,
        String description,
        BigDecimal amount,
        String status,
        Instant createdAt,
        Instant expiresAt,
        Instant paidAt,
        String bankRef) {

    public static VaResponse from(VirtualAccount va) {
        return new VaResponse(va.vaNumber(), va.billerCode(), va.description(), va.amount(),
                va.status().name(), va.createdAt(), va.expiresAt(), va.paidAt(), va.bankRef());
    }
}

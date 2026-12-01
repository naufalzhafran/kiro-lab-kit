package com.labbank.va.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Settlement(String vaNumber, String bankRef, BigDecimal amount, String payerAccount, Instant settledAt) {
}

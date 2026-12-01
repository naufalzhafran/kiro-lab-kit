package com.labbank.payment.domain;

import java.math.BigDecimal;

public record Account(String accountNumber, String ownerName, BigDecimal balance) {
}

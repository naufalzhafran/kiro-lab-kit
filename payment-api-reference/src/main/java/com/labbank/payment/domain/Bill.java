package com.labbank.payment.domain;

import java.math.BigDecimal;

public record Bill(String billNumber, String biller, String customerName, BigDecimal amount, BillStatus status) {
}

package com.labbank.payment.api;

import com.labbank.payment.domain.Inquiry;
import java.math.BigDecimal;
import java.time.Instant;

public record InquiryResponse(
        String inquiryId,
        String billNumber,
        String biller,
        String customerName,
        BigDecimal amount,
        BigDecimal adminFee,
        BigDecimal total,
        Instant expiresAt) {

    static InquiryResponse from(Inquiry inquiry) {
        return new InquiryResponse(
                inquiry.inquiryId(),
                inquiry.billNumber(),
                inquiry.biller(),
                inquiry.customerName(),
                inquiry.amount(),
                inquiry.adminFee(),
                inquiry.total(),
                inquiry.expiresAt());
    }
}

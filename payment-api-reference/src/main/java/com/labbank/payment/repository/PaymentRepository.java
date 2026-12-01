package com.labbank.payment.repository;

import com.labbank.payment.domain.Payment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository {

    private final JdbcTemplate jdbc;

    public PaymentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Payment payment) {
        jdbc.update(
                "INSERT INTO payments (reference_number, inquiry_id, bill_number, source_account, total, paid_at)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                payment.referenceNumber(),
                payment.inquiryId(),
                payment.billNumber(),
                payment.sourceAccount(),
                payment.total().toPlainString(),
                payment.paidAt().toString());
    }
}

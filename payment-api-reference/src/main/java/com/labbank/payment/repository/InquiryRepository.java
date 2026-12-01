package com.labbank.payment.repository;

import com.labbank.payment.domain.Inquiry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InquiryRepository {

    private final JdbcTemplate jdbc;

    public InquiryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Inquiry inquiry) {
        jdbc.update(
                "INSERT INTO inquiries (inquiry_id, bill_number, biller, customer_name, amount, admin_fee, total,"
                        + " created_at, expires_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                inquiry.inquiryId(),
                inquiry.billNumber(),
                inquiry.biller(),
                inquiry.customerName(),
                inquiry.amount().toPlainString(),
                inquiry.adminFee().toPlainString(),
                inquiry.total().toPlainString(),
                inquiry.createdAt().toString(),
                inquiry.expiresAt().toString());
    }

    public Optional<Inquiry> findById(String inquiryId) {
        return jdbc.query(
                        "SELECT inquiry_id, bill_number, biller, customer_name, amount, admin_fee, total, created_at,"
                                + " expires_at FROM inquiries WHERE inquiry_id = ?",
                        (rs, rowNum) -> new Inquiry(
                                rs.getString("inquiry_id"),
                                rs.getString("bill_number"),
                                rs.getString("biller"),
                                rs.getString("customer_name"),
                                new BigDecimal(rs.getString("amount")),
                                new BigDecimal(rs.getString("admin_fee")),
                                new BigDecimal(rs.getString("total")),
                                Instant.parse(rs.getString("created_at")),
                                Instant.parse(rs.getString("expires_at"))),
                        inquiryId)
                .stream()
                .findFirst();
    }
}

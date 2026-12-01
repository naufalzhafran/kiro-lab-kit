package com.labbank.payment.repository;

import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BillRepository {

    private final JdbcTemplate jdbc;

    public BillRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Bill> findByNumber(String billNumber) {
        return jdbc.query(
                        "SELECT bill_number, biller, customer_name, amount, status FROM bills WHERE bill_number = ?",
                        (rs, rowNum) -> new Bill(
                                rs.getString("bill_number"),
                                rs.getString("biller"),
                                rs.getString("customer_name"),
                                new BigDecimal(rs.getString("amount")),
                                BillStatus.valueOf(rs.getString("status"))),
                        billNumber)
                .stream()
                .findFirst();
    }

    /** Marks an UNPAID bill as PAID. Returns false if the bill was already PAID. */
    public boolean markPaid(String billNumber) {
        int updated = jdbc.update(
                "UPDATE bills SET status = 'PAID' WHERE bill_number = ? AND status = 'UNPAID'", billNumber);
        return updated == 1;
    }
}

package com.labbank.va.repository;

import com.labbank.va.domain.Settlement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SettlementRepository {

    private final JdbcTemplate jdbc;

    public SettlementRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Settlement s) {
        jdbc.update("""
                INSERT INTO settlements (va_number, bank_ref, amount, payer_account, settled_at)
                VALUES (?, ?, ?, ?, ?)""",
                s.vaNumber(), s.bankRef(), s.amount().toPlainString(), s.payerAccount(), s.settledAt().toString());
    }

    public int countByVa(String vaNumber) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM settlements WHERE va_number = ?", Integer.class, vaNumber);
        return n == null ? 0 : n;
    }
}

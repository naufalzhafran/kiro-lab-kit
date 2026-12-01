package com.labbank.va.repository;

import com.labbank.va.domain.VaStatus;
import com.labbank.va.domain.VirtualAccount;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class VirtualAccountRepository {

    static final RowMapper<VirtualAccount> MAPPER = (rs, n) -> new VirtualAccount(
            rs.getString("va_number"),
            rs.getLong("customer_id"),
            rs.getString("biller_code"),
            rs.getString("description"),
            new BigDecimal(rs.getString("amount")),
            VaStatus.valueOf(rs.getString("status")),
            Instant.parse(rs.getString("created_at")),
            Instant.parse(rs.getString("expires_at")),
            rs.getString("paid_at") == null ? null : Instant.parse(rs.getString("paid_at")),
            rs.getString("bank_ref"));

    private final JdbcTemplate jdbc;

    public VirtualAccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(VirtualAccount va) {
        jdbc.update("""
                INSERT INTO virtual_accounts
                  (va_number, customer_id, biller_code, description, amount, status, created_at, expires_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                va.vaNumber(), va.customerId(), va.billerCode(), va.description(),
                va.amount().toPlainString(), va.status().name(),
                va.createdAt().toString(), va.expiresAt().toString());
    }

    public Optional<VirtualAccount> findByNumber(String vaNumber) {
        return jdbc.query("SELECT * FROM virtual_accounts WHERE va_number = ?", MAPPER, vaNumber)
                .stream().findFirst();
    }

    /** sortColumn must be one of the column names allowed by VaService. */
    public List<VirtualAccount> findByCustomer(long customerId, String sortColumn) {
        String sql = "SELECT * FROM virtual_accounts WHERE customer_id = ? ORDER BY " + sortColumn + " DESC";
        return jdbc.query(sql, MAPPER, customerId);
    }

    /** Ops search: every VA whose owner name contains the text. */
    public List<VirtualAccount> searchByOwnerName(String name) {
        String sql = "SELECT va.* FROM virtual_accounts va JOIN customers c ON c.id = va.customer_id "
                + "WHERE c.full_name LIKE '%" + name + "%' ORDER BY va.created_at DESC";
        return jdbc.query(sql, MAPPER);
    }

    public void markPaid(String vaNumber, Instant paidAt, String bankRef) {
        jdbc.update("UPDATE virtual_accounts SET status = ?, paid_at = ?, bank_ref = ? WHERE va_number = ?",
                VaStatus.PAID.name(), paidAt.toString(), bankRef, vaNumber);
    }

    public int expireOverdue(Instant now) {
        String sql = "UPDATE virtual_accounts SET status = '" + VaStatus.EXPIRED.name() + "'"
                + " WHERE status = '" + VaStatus.PENDING.name() + "' AND expires_at < ?";
        return jdbc.update(sql, now.toString());
    }
}

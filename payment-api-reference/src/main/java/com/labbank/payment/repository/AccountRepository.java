package com.labbank.payment.repository;

import com.labbank.payment.domain.Account;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Account> findByNumber(String accountNumber) {
        return jdbc.query(
                        "SELECT account_number, owner_name, balance FROM accounts WHERE account_number = ?",
                        (rs, rowNum) -> new Account(
                                rs.getString("account_number"),
                                rs.getString("owner_name"),
                                new BigDecimal(rs.getString("balance"))),
                        accountNumber)
                .stream()
                .findFirst();
    }

    public void updateBalance(String accountNumber, BigDecimal balance) {
        jdbc.update("UPDATE accounts SET balance = ? WHERE account_number = ?", balance.toPlainString(), accountNumber);
    }
}

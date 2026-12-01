package com.labbank.va.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SessionRepository {

    private final JdbcTemplate jdbc;

    public SessionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String token, long customerId, Instant createdAt) {
        jdbc.update("INSERT INTO sessions (token, customer_id, created_at) VALUES (?, ?, ?)",
                token, customerId, createdAt.toString());
    }

    public Optional<Long> findCustomerId(String token) {
        return jdbc.query("SELECT customer_id FROM sessions WHERE token = ?",
                (rs, n) -> rs.getLong("customer_id"), token).stream().findFirst();
    }
}

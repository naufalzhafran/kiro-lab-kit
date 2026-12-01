package com.labbank.va.repository;

import com.labbank.va.domain.Customer;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository {

    private static final RowMapper<Customer> MAPPER = (rs, n) -> new Customer(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("password_sha1"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("nik"),
            rs.getString("account_number"),
            rs.getString("role"));

    private final JdbcTemplate jdbc;

    public CustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Customer> findByUsername(String username) {
        return jdbc.query("SELECT * FROM customers WHERE username = ?", MAPPER, username).stream().findFirst();
    }

    public Optional<Customer> findById(long id) {
        return jdbc.query("SELECT * FROM customers WHERE id = ?", MAPPER, id).stream().findFirst();
    }
}

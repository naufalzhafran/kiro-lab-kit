package com.labbank.va.repository;

import com.labbank.va.domain.Biller;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BillerRepository {

    private static final RowMapper<Biller> MAPPER = (rs, n) ->
            new Biller(rs.getString("code"), rs.getString("name"), rs.getString("va_prefix"));

    private final JdbcTemplate jdbc;

    public BillerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Biller> findByCode(String code) {
        return jdbc.query("SELECT * FROM billers WHERE code = ?", MAPPER, code).stream().findFirst();
    }

    public List<Biller> findAll() {
        return jdbc.query("SELECT * FROM billers ORDER BY name", MAPPER);
    }
}

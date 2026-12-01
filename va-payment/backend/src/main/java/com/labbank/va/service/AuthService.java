package com.labbank.va.service;

import com.labbank.va.domain.Customer;
import com.labbank.va.repository.CustomerRepository;
import com.labbank.va.repository.SessionRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public record LoginResult(String token, Customer customer) {
    }

    private final CustomerRepository customers;
    private final SessionRepository sessions;
    private final Clock clock;

    public AuthService(CustomerRepository customers, SessionRepository sessions, Clock clock) {
        this.customers = customers;
        this.sessions = sessions;
        this.clock = clock;
    }

    public LoginResult login(String username, String password) {
        Customer customer = customers.findByUsername(username)
                .filter(c -> c.passwordSha1().equals(sha1(password)))
                .orElseThrow(() -> new UnauthorizedException("Wrong username or password"));

        String token = UUID.randomUUID().toString();
        sessions.insert(token, customer.id(), Instant.now(clock));
        log.info("login ok user={} name={} phone={} nik={} account={}",
                customer.username(), customer.fullName(), customer.phone(), customer.nik(), customer.accountNumber());
        return new LoginResult(token, customer);
    }

    static String sha1(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

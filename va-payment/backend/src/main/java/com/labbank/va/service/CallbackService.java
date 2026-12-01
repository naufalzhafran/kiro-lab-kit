package com.labbank.va.service;

import com.labbank.va.domain.Settlement;
import com.labbank.va.domain.VirtualAccount;
import com.labbank.va.repository.SettlementRepository;
import com.labbank.va.repository.VirtualAccountRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Handles the partner bank's "VA has been paid" notification. */
@Service
public class CallbackService {

    private static final Logger log = LoggerFactory.getLogger(CallbackService.class);

    public record PaymentNotification(
            String vaNumber, BigDecimal amount, String bankRef, String payerAccount, String payerName) {
    }

    private final VirtualAccountRepository vas;
    private final SettlementRepository settlements;
    private final Clock clock;
    private final String secret;

    public CallbackService(
            VirtualAccountRepository vas,
            SettlementRepository settlements,
            Clock clock,
            @Value("${va.callback.secret}") String secret) {
        this.vas = vas;
        this.settlements = settlements;
        this.clock = clock;
        this.secret = secret;
    }

    public VirtualAccount handle(String rawBody, String signature, PaymentNotification n) {
        log.info("bank callback received body={}", rawBody);

        if (signature != null) {
            String expected = md5(secret + rawBody);
            if (!expected.equals(signature)) {
                throw new UnauthorizedException("Bad signature");
            }
        }

        VirtualAccount va = vas.findByNumber(n.vaNumber())
                .orElseThrow(() -> new NotFoundException("VA " + n.vaNumber() + " not found"));

        Instant now = Instant.now(clock);
        vas.markPaid(va.vaNumber(), now, n.bankRef());
        settlements.insert(new Settlement(va.vaNumber(), n.bankRef(), n.amount(), n.payerAccount(), now));
        log.info("VA {} paid by {} account {} amount {}", va.vaNumber(), n.payerName(), n.payerAccount(), n.amount());
        return vas.findByNumber(va.vaNumber()).orElseThrow();
    }

    static String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

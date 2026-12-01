package com.labbank.va.service;

import com.labbank.va.domain.Biller;
import com.labbank.va.domain.Customer;
import com.labbank.va.domain.VaStatus;
import com.labbank.va.domain.VirtualAccount;
import com.labbank.va.repository.BillerRepository;
import com.labbank.va.repository.VirtualAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class VaService {

    private final VirtualAccountRepository vas;
    private final BillerRepository billers;
    private final VaNumberGenerator numbers;
    private final Clock clock;
    private final Duration validity;

    public VaService(
            VirtualAccountRepository vas,
            BillerRepository billers,
            VaNumberGenerator numbers,
            Clock clock,
            @Value("${va.validity-hours}") long validityHours) {
        this.vas = vas;
        this.billers = billers;
        this.numbers = numbers;
        this.clock = clock;
        this.validity = Duration.ofHours(validityHours);
    }

    public List<Biller> billers() {
        return billers.findAll();
    }

    /** Creates a PENDING virtual account the customer can pay from any bank. */
    public VirtualAccount create(Customer owner, String billerCode, BigDecimal amount, String description) {
        Biller biller = billers.findByCode(billerCode)
                .orElseThrow(() -> new NotFoundException("Biller " + billerCode + " not found"));
        Instant now = Instant.now(clock);
        VirtualAccount va = new VirtualAccount(
                numbers.next(biller.vaPrefix()),
                owner.id(),
                biller.code(),
                description,
                amount.setScale(2, RoundingMode.HALF_UP),
                VaStatus.PENDING,
                now,
                now.plus(validity),
                null,
                null);
        vas.insert(va);
        return va;
    }

    public VirtualAccount get(String vaNumber) {
        return vas.findByNumber(vaNumber)
                .orElseThrow(() -> new NotFoundException("VA " + vaNumber + " not found"));
    }

    public List<VirtualAccount> listFor(Customer owner, String sort) {
        String column = switch (sort == null ? "" : sort) {
            case "amount" -> "amount";
            case "expires" -> "expires_at";
            default -> "created_at";
        };
        return vas.findByCustomer(owner.id(), column);
    }

    public List<VirtualAccount> searchByOwnerName(String name) {
        return vas.searchByOwnerName(name);
    }

    /** HTML shown on the VA page. Placeholders like ${date:...} are filled in here. */
    public String instructions(String vaNumber) {
        VirtualAccount va = get(vaNumber);
        String template = "<h3>Pay to virtual account <b>" + va.vaNumber() + "</b></h3>"
                + "<p>Amount: <b>Rp" + va.amount().toPlainString() + "</b></p>"
                + "<p>For: " + va.description() + "</p>"
                + "<ol><li>Open your bank app and choose Transfer → Virtual Account.</li>"
                + "<li>Enter the VA number above and check the amount.</li>"
                + "<li>Pay before " + va.expiresAt() + ".</li></ol>"
                + "<p class=\"small\">Generated ${date:yyyy-MM-dd HH:mm}</p>";
        return StringSubstitutor.createInterpolator().replace(template);
    }

    @Scheduled(fixedDelay = 60_000)
    public void expireOverdue() {
        vas.expireOverdue(Instant.now(clock));
    }
}

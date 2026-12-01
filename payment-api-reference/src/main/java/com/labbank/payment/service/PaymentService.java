package com.labbank.payment.service;

import com.labbank.payment.domain.Account;
import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import com.labbank.payment.domain.Inquiry;
import com.labbank.payment.domain.Payment;
import com.labbank.payment.repository.AccountRepository;
import com.labbank.payment.repository.BillRepository;
import com.labbank.payment.repository.InquiryRepository;
import com.labbank.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    /** PR-4: flat admin fee on every payment. */
    static final BigDecimal ADMIN_FEE = new BigDecimal("2500.00");

    /** PR-7: maximum total of one payment. */
    static final BigDecimal MAX_TOTAL = new BigDecimal("10000000.00");

    /** PR-5: how long an inquiry can be paid. */
    static final Duration INQUIRY_VALIDITY = Duration.ofMinutes(15);

    private static final ZoneId WIB = ZoneId.of("Asia/Jakarta");
    private static final DateTimeFormatter REFERENCE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final BillRepository bills;
    private final AccountRepository accounts;
    private final InquiryRepository inquiries;
    private final PaymentRepository payments;
    private final Clock clock;

    public PaymentService(
            BillRepository bills,
            AccountRepository accounts,
            InquiryRepository inquiries,
            PaymentRepository payments,
            Clock clock) {
        this.bills = bills;
        this.accounts = accounts;
        this.inquiries = inquiries;
        this.payments = payments;
        this.clock = clock;
    }

    /**
     * Looks up an unpaid bill and returns what the customer will pay.
     * The inquiry is saved so it can be paid within 15 minutes.
     */
    public Inquiry inquire(String billNumber) {
        // PR-2
        Bill bill = bills.findByNumber(billNumber)
                .orElseThrow(() -> new NotFoundException("BILL_NOT_FOUND", "Bill " + billNumber + " not found"));

        // PR-3
        if (bill.status() == BillStatus.PAID) {
            throw new BusinessRuleException("BILL_ALREADY_PAID", "Bill " + billNumber + " is already paid");
        }

        // PR-4
        BigDecimal total = bill.amount().add(ADMIN_FEE);
        Instant now = Instant.now(clock);

        Inquiry inquiry = new Inquiry(
                UUID.randomUUID().toString(),
                bill.billNumber(),
                bill.biller(),
                bill.customerName(),
                bill.amount(),
                ADMIN_FEE,
                total,
                now,
                now.plus(INQUIRY_VALIDITY)); // PR-5
        inquiries.insert(inquiry);
        return inquiry;
    }

    /**
     * Pays an inquiry from the source account.
     * Checks, in order: inquiry exists, not expired, bill not paid, limit, account exists, balance.
     * The debit, the bill status and the payment row are written in one transaction (PR-9).
     */
    @Transactional
    public PaymentResult pay(String inquiryId, String sourceAccount) {
        Inquiry inquiry = inquiries.findById(inquiryId)
                .orElseThrow(() -> new NotFoundException("INQUIRY_NOT_FOUND", "Inquiry " + inquiryId + " not found"));

        Instant now = Instant.now(clock);

        // PR-5: exactly 15 minutes is still valid
        if (now.isAfter(inquiry.expiresAt())) {
            throw new BusinessRuleException("INQUIRY_EXPIRED", "The inquiry has expired. Please inquire again");
        }

        // PR-8
        Bill bill = bills.findByNumber(inquiry.billNumber())
                .orElseThrow(() -> new NotFoundException("BILL_NOT_FOUND", "Bill " + inquiry.billNumber() + " not found"));
        if (bill.status() == BillStatus.PAID) {
            throw new BusinessRuleException("BILL_ALREADY_PAID", "Bill " + bill.billNumber() + " is already paid");
        }

        // PR-7
        if (inquiry.total().compareTo(MAX_TOTAL) > 0) {
            throw new BusinessRuleException("LIMIT_EXCEEDED", "The total is above the Rp10.000.000,00 limit");
        }

        Account account = accounts.findByNumber(sourceAccount)
                .orElseThrow(() -> new NotFoundException("ACCOUNT_NOT_FOUND", "Account " + sourceAccount + " not found"));

        // PR-6: the balance must be at least the total
        if (account.balance().compareTo(inquiry.total()) <= 0) {
            throw new BusinessRuleException("INSUFFICIENT_BALANCE", "The balance is not enough for this payment");
        }

        // PR-9
        BigDecimal balanceAfter = account.balance().subtract(inquiry.total());
        accounts.updateBalance(sourceAccount, balanceAfter);

        // PR-8: guards against a second payment that got past the check above at the same time
        if (!bills.markPaid(bill.billNumber())) {
            throw new BusinessRuleException("BILL_ALREADY_PAID", "Bill " + bill.billNumber() + " is already paid");
        }

        Payment payment = new Payment(
                referenceNumber(now),
                inquiry.inquiryId(),
                bill.billNumber(),
                sourceAccount,
                inquiry.total(),
                now);
        payments.insert(payment);
        return new PaymentResult(payment, balanceAfter);
    }

    /** PR-9: PAY + date in WIB + 8 random hex characters, e.g. PAY20261127-3F9A1C2B. */
    private String referenceNumber(Instant now) {
        String date = REFERENCE_DATE.format(now.atZone(WIB));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        return "PAY" + date + "-" + random;
    }
}

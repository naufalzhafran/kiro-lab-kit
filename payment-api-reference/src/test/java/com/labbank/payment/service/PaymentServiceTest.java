package com.labbank.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.labbank.payment.domain.Account;
import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import com.labbank.payment.domain.Inquiry;
import com.labbank.payment.repository.AccountRepository;
import com.labbank.payment.repository.BillRepository;
import com.labbank.payment.repository.InquiryRepository;
import com.labbank.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    static final Instant NOW = Instant.parse("2026-11-27T03:00:00Z");

    @Mock BillRepository bills;
    @Mock AccountRepository accounts;
    @Mock InquiryRepository inquiries;
    @Mock PaymentRepository payments;

    PaymentService service;

    @BeforeEach
    void setUp() {
        service = new PaymentService(bills, accounts, inquiries, payments, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    // Task 3
    @Test
    void inquire_returnsTotalWithAdminFee() {
        when(bills.findByNumber("512345678901")).thenReturn(Optional.of(
                new Bill("512345678901", "PLN", "Andi Pratama", new BigDecimal("350000.00"), BillStatus.UNPAID)));

        Inquiry inquiry = service.inquire("512345678901");

        assertThat(inquiry.adminFee()).isEqualByComparingTo("2500.00");
        assertThat(inquiry.total()).isEqualByComparingTo("352500.00");
        verify(inquiries).insert(inquiry);
    }

    // Task 4
    @Test
    void pay_debitsAccountAndMarksBillPaid() {
        Inquiry inquiry = new Inquiry("inq-1", "512345678901", "PLN", "Andi Pratama",
                new BigDecimal("350000.00"), new BigDecimal("2500.00"), new BigDecimal("352500.00"),
                NOW, NOW.plusSeconds(900));
        when(inquiries.findById("inq-1")).thenReturn(Optional.of(inquiry));
        when(bills.findByNumber("512345678901")).thenReturn(Optional.of(
                new Bill("512345678901", "PLN", "Andi Pratama", new BigDecimal("350000.00"), BillStatus.UNPAID)));
        when(accounts.findByNumber("1000000001")).thenReturn(Optional.of(
                new Account("1000000001", "Andi Pratama", new BigDecimal("1500000.00"))));
        when(bills.markPaid("512345678901")).thenReturn(true);

        PaymentResult result = service.pay("inq-1", "1000000001");

        assertThat(result.balanceAfter()).isEqualByComparingTo("1147500.00");
        assertThat(result.payment().referenceNumber()).startsWith("PAY20261127-");
        verify(accounts).updateBalance("1000000001", new BigDecimal("1147500.00"));
    }
}

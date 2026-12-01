package com.labbank.va.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.labbank.va.domain.Biller;
import com.labbank.va.domain.Customer;
import com.labbank.va.domain.VaStatus;
import com.labbank.va.domain.VirtualAccount;
import com.labbank.va.repository.BillerRepository;
import com.labbank.va.repository.VirtualAccountRepository;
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
class VaServiceTest {

    static final Instant NOW = Instant.parse("2026-11-27T03:00:00Z");
    static final Customer ANDI = new Customer(1, "andi", "x", "Andi Pratama", "081200000001",
            "3171000000000001", "1000000001", "CUSTOMER");

    @Mock VirtualAccountRepository vas;
    @Mock BillerRepository billers;

    VaService service;

    @BeforeEach
    void setUp() {
        service = new VaService(vas, billers, new VaNumberGenerator(), Clock.fixed(NOW, ZoneOffset.UTC), 24);
    }

    @Test
    void create_givesPendingVaWithBillerPrefixValidFor24Hours() {
        when(billers.findByCode("LABSHOP")).thenReturn(Optional.of(new Biller("LABSHOP", "Lab Shop", "88081")));

        VirtualAccount va = service.create(ANDI, "LABSHOP", new BigDecimal("450000"), "Order #A-1001");

        assertThat(va.vaNumber()).startsWith("88081").hasSize(16);
        assertThat(va.status()).isEqualTo(VaStatus.PENDING);
        assertThat(va.amount()).isEqualByComparingTo("450000.00");
        assertThat(va.expiresAt()).isEqualTo(NOW.plusSeconds(24 * 3600));
        verify(vas).insert(any());
    }

    @Test
    void listFor_sortsByCreatedAtWhenSortIsUnknown() {
        service.listFor(ANDI, "whatever");

        verify(vas).findByCustomer(1, "created_at");
    }
}

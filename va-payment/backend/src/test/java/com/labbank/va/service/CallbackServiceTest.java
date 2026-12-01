package com.labbank.va.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.labbank.va.domain.VaStatus;
import com.labbank.va.domain.VirtualAccount;
import com.labbank.va.repository.SettlementRepository;
import com.labbank.va.repository.VirtualAccountRepository;
import com.labbank.va.service.CallbackService.PaymentNotification;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CallbackServiceTest {

    static final Instant NOW = Instant.parse("2026-11-27T03:00:00Z");

    @Mock VirtualAccountRepository vas;
    @Mock SettlementRepository settlements;

    @Test
    void handle_marksVaPaidWhenSignatureMatches() {
        CallbackService service = new CallbackService(vas, settlements, Clock.fixed(NOW, ZoneOffset.UTC), "s3cret");
        VirtualAccount pending = new VirtualAccount("8808100001234567", 1, "LABSHOP", "Order",
                new BigDecimal("450000.00"), VaStatus.PENDING, NOW, NOW.plusSeconds(3600), null, null);
        VirtualAccount paid = new VirtualAccount("8808100001234567", 1, "LABSHOP", "Order",
                new BigDecimal("450000.00"), VaStatus.PAID, NOW, NOW.plusSeconds(3600), NOW, "BRF-1");
        when(vas.findByNumber("8808100001234567")).thenReturn(Optional.of(pending), Optional.of(paid));
        String body = "{\"vaNumber\":\"8808100001234567\",\"amount\":450000.00,\"bankRef\":\"BRF-1\"}";

        VirtualAccount result = service.handle(body, CallbackService.md5("s3cret" + body),
                new PaymentNotification("8808100001234567", new BigDecimal("450000.00"), "BRF-1", "2000000009", "Sari"));

        assertThat(result.status()).isEqualTo(VaStatus.PAID);
        verify(vas).markPaid("8808100001234567", NOW, "BRF-1");
        verify(settlements).insert(any());
    }
}

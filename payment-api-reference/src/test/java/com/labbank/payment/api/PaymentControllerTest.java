package com.labbank.payment.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.labbank.payment.domain.Inquiry;
import com.labbank.payment.service.PaymentService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Task 5
@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PaymentService service;

    @Test
    void inquiry_returns200WithTotal() throws Exception {
        Instant now = Instant.parse("2026-11-27T03:00:00Z");
        when(service.inquire("512345678901")).thenReturn(new Inquiry("inq-1", "512345678901", "PLN",
                "Andi Pratama", new BigDecimal("350000.00"), new BigDecimal("2500.00"),
                new BigDecimal("352500.00"), now, now.plusSeconds(900)));

        mvc.perform(post("/api/payments/inquiry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"billNumber\":\"512345678901\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inquiryId").value("inq-1"))
                .andExpect(jsonPath("$.total").value(352500.00));
    }
}

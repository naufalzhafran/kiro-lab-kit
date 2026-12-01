package com.labbank.payment.api;

import com.labbank.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/inquiry")
    public InquiryResponse inquiry(@Valid @RequestBody InquiryRequest request) {
        return InquiryResponse.from(service.inquire(request.billNumber()));
    }

    @PostMapping("/pay")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@Valid @RequestBody PayRequest request) {
        return PaymentResponse.from(service.pay(request.inquiryId(), request.sourceAccount()));
    }
}

package com.labbank.va.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labbank.va.service.CallbackService;
import com.labbank.va.service.CallbackService.PaymentNotification;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Called by the partner bank when a customer pays a VA. */
@RestController
public class BankCallbackController {

    private final CallbackService service;
    private final ObjectMapper json;

    public BankCallbackController(CallbackService service, ObjectMapper json) {
        this.service = service;
        this.json = json;
    }

    @PostMapping("/api/callbacks/bank-payment")
    public VaResponse paid(@RequestBody String rawBody,
                           @RequestHeader(value = "X-Signature", required = false) String signature)
            throws JsonProcessingException {
        PaymentNotification notification = json.readValue(rawBody, PaymentNotification.class);
        return VaResponse.from(service.handle(rawBody, signature, notification));
    }
}

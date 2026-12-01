package com.labbank.va.api;

import com.labbank.va.config.AuthFilter;
import com.labbank.va.domain.Biller;
import com.labbank.va.domain.Customer;
import com.labbank.va.service.VaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VaController {

    private final VaService service;

    public VaController(VaService service) {
        this.service = service;
    }

    @GetMapping("/api/billers")
    public List<Biller> billers() {
        return service.billers();
    }

    @PostMapping("/api/va")
    @ResponseStatus(HttpStatus.CREATED)
    public VaResponse create(@RequestAttribute(AuthFilter.CUSTOMER) Customer me,
                             @Valid @RequestBody CreateVaRequest request) {
        return VaResponse.from(service.create(me, request.billerCode(), request.amount(), request.description()));
    }

    @GetMapping("/api/va")
    public List<VaResponse> mine(@RequestAttribute(AuthFilter.CUSTOMER) Customer me,
                                 @RequestParam(required = false) String sort) {
        return service.listFor(me, sort).stream().map(VaResponse::from).toList();
    }

    @GetMapping("/api/va/{vaNumber}")
    public VaResponse get(@PathVariable String vaNumber) {
        return VaResponse.from(service.get(vaNumber));
    }

    @GetMapping(value = "/api/va/{vaNumber}/instructions", produces = MediaType.TEXT_HTML_VALUE)
    public String instructions(@PathVariable String vaNumber) {
        return service.instructions(vaNumber);
    }
}

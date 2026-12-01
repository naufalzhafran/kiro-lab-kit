package com.labbank.va.api;

import com.labbank.va.service.VaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Back-office search for the operations team. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final VaService service;

    public AdminController(VaService service) {
        this.service = service;
    }

    @GetMapping("/va/search")
    public List<VaResponse> search(@RequestParam String name) {
        return service.searchByOwnerName(name).stream().map(VaResponse::from).toList();
    }
}

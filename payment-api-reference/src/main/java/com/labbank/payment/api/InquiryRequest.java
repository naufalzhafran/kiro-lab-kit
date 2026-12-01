package com.labbank.payment.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record InquiryRequest(
        @NotBlank(message = "billNumber is required")
        @Pattern(regexp = "\\d{12}", message = "billNumber must be exactly 12 digits") // PR-1
        String billNumber) {
}

package com.labbank.payment.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PayRequest(
        @NotBlank(message = "inquiryId is required")
        String inquiryId,

        @NotBlank(message = "sourceAccount is required")
        @Pattern(regexp = "\\d{10}", message = "sourceAccount must be exactly 10 digits") // PR-1
        String sourceAccount) {
}

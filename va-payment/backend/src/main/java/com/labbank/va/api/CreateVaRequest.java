package com.labbank.va.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateVaRequest(
        @NotBlank String billerCode,
        @NotNull @Positive BigDecimal amount,
        @Size(max = 200) String description) {
}

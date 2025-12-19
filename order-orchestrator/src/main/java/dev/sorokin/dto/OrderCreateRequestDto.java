package dev.sorokin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record OrderCreateRequestDto(
        @NotBlank(message = "Address cannot be empty")
        @Size(min = 5, max = 200, message = "Address must be between 5 and 200 characters")
        String address,

        @NotNull(message = "Client estimate cannot be null")
        @Positive(message = "Client estimate must be positive")
        BigDecimal clientEstimate,

        @NotNull(message = "Customer ID cannot be null")
        @Positive(message = "Customer ID must be positive")
        Long customerId
) { }
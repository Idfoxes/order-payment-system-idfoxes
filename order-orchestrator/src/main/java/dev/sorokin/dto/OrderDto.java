package dev.sorokin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record OrderDto(
        @NotNull(message = "Order ID cannot be null")
        UUID id,

        @NotBlank(message = "Address cannot be empty")
        @Size(min = 5, max = 200, message = "Address must be between 5 and 200 characters")
        String address,

        @NotNull(message = "Client estimate cannot be null")
        @Positive(message = "Client estimate must be positive")
        BigDecimal clientEstimate,

        @PositiveOrZero(message = "Final amount must be positive or zero")
        BigDecimal finalAmount,

        @PositiveOrZero(message = "Authorized amount must be positive or zero")
        BigDecimal authorizedAmount,

        @PositiveOrZero(message = "Captured amount must be positive or zero")
        BigDecimal capturedAmount,

        String paymentStatus,

        @Size(max = 500, message = "Failure reason cannot exceed 500 characters")
        String failureReason
) {}
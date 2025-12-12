package dev.sorokin.api;

import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record OrderDto(
        UUID id,
        String address,
        BigDecimal clientEstimate,
        BigDecimal finalAmount,
        BigDecimal authorizedAmount,
        BigDecimal capturedAmount,
        String paymentStatus,
        String failureReason
) {}
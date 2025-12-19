package dev.sorokin.api.dto;

import java.math.BigDecimal;

public record CustomerRequestDto(
        Long customerId,
        BigDecimal amount
) { }
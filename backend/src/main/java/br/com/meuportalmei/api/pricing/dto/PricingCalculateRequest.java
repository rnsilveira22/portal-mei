package br.com.meuportalmei.api.pricing.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PricingCalculateRequest(
        @NotNull BigDecimal cost,
        @NotNull String method,
        @NotNull BigDecimal percent
) {
}

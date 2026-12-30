package br.com.meuportalmei.api.receipt.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiptCreateRequest(
        @NotBlank String payerName,
        String payerDocument,
        @NotBlank String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        String paymentMethod,
        @NotNull LocalDate issuedAt
) {
}

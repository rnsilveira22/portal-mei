package br.com.meuportalmei.api.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record FinancialEntryRequest(
        @NotBlank String type,
        String category,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate entryDate,
        LocalDate paymentDate,
        String description,
        UUID quoteId,
        UUID receiptId
) {
}

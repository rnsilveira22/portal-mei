package br.com.meuportalmei.api.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record FinancialEntryResponse(
        UUID id,
        String type,
        String category,
        BigDecimal amount,
        LocalDate entryDate,
        LocalDate paymentDate,
        String description,
        UUID quoteId,
        UUID receiptId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

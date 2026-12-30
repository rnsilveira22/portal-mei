package br.com.meuportalmei.api.quote.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record QuoteResponse(
        UUID id,
        String number,
        String status,
        String clientName,
        String clientEmail,
        String clientPhone,
        String clientDocument,
        LocalDate validUntil,
        String notes,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        List<QuoteItemResponse> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

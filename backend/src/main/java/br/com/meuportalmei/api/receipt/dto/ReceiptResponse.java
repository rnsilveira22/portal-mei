package br.com.meuportalmei.api.receipt.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReceiptResponse(
        UUID id,
        String number,
        String payerName,
        String payerDocument,
        String description,
        BigDecimal amount,
        String paymentMethod,
        LocalDate issuedAt,
        OffsetDateTime createdAt
) {
}

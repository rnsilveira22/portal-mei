package br.com.meuportalmei.api.quote.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record QuoteCreateRequest(
        @NotBlank String clientName,
        String clientEmail,
        String clientPhone,
        String clientDocument,
        LocalDate validUntil,
        String notes,
        BigDecimal discountAmount,
        @NotEmpty @Valid List<QuoteItemRequest> items
) {
}

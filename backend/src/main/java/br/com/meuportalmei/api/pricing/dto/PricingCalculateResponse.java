package br.com.meuportalmei.api.pricing.dto;

import java.math.BigDecimal;

public record PricingCalculateResponse(
        String method,
        BigDecimal cost,
        BigDecimal percent,
        BigDecimal suggestedPrice,
        BigDecimal equivalentOtherMethodPercent,
        Breakdown breakdown
) {
    public record Breakdown(
            BigDecimal cost,
            BigDecimal marginAmount,
            BigDecimal price
    ) {
    }
}

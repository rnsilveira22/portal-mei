package br.com.meuportalmei.api.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialSummaryResponse(
        Period period,
        BigDecimal revenueTotal,
        BigDecimal expenseTotal,
        BigDecimal financialResult,
        BigDecimal yearToDateRevenue,
        BigDecimal annualRevenueLimit,
        String currency
) {
    public record Period(LocalDate from, LocalDate to) {
    }
}

package br.com.meuportalmei.api.dashboard.dto;

import br.com.meuportalmei.api.plan.dto.CurrentPlanResponse;

import java.math.BigDecimal;

public record DashboardResponse(
        String greetingName,
        BigDecimal monthRevenue,
        BigDecimal monthExpense,
        BigDecimal monthResult,
        BigDecimal yearToDateRevenue,
        long quotesThisMonth,
        long receiptsThisMonth,
        CurrentPlanResponse plan
) {
}

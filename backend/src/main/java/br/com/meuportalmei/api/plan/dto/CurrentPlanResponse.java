package br.com.meuportalmei.api.plan.dto;

import java.util.List;

public record CurrentPlanResponse(
        String planCode,
        List<PlanLimitDto> limits
) {
}

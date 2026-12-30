package br.com.meuportalmei.api.plan.dto;

public record PlanLimitDto(
        String resource,
        Integer limitValue,
        Integer used
) {
}

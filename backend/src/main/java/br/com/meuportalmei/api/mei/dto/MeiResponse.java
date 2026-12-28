package br.com.meuportalmei.api.mei.dto;

import java.util.UUID;

public record MeiResponse(
        UUID id,
        String legalName,
        String tradeName,
        String cnpj,
        String email,
        String phone,
        String addressStreet,
        String addressNumber,
        String addressCity,
        String addressState,
        String addressZip
) {
}

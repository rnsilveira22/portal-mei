package br.com.meuportalmei.api.mei.dto;

import jakarta.validation.constraints.Size;

public record MeiUpdateRequest(
        @Size(max = 255) String legalName,
        @Size(max = 255) String tradeName,
        @Size(max = 18) String cnpj,
        @Size(max = 255) String email,
        @Size(max = 50) String phone,
        @Size(max = 255) String addressStreet,
        @Size(max = 50) String addressNumber,
        @Size(max = 120) String addressCity,
        @Size(max = 2) String addressState,
        @Size(max = 20) String addressZip
) {
}

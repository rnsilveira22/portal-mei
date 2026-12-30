package br.com.meuportalmei.application;

import br.com.meuportalmei.api.mei.dto.MeiResponse;
import br.com.meuportalmei.api.mei.dto.MeiUpdateRequest;
import br.com.meuportalmei.domain.mei.Mei;
import br.com.meuportalmei.domain.mei.MeiRepository;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MeiService {

    private final MeiRepository meiRepository;

    public MeiService(MeiRepository meiRepository) {
        this.meiRepository = meiRepository;
    }

    @Transactional(readOnly = true)
    public MeiResponse getCurrent() {
        UUID meiId = SecurityUtils.currentMeiId();
        Mei mei = meiRepository.findById(meiId)
                .orElseThrow(() -> new ApiException("MEI_NOT_FOUND", "MEI não encontrado", HttpStatus.NOT_FOUND));
        return toResponse(mei);
    }

    @Transactional
    public MeiResponse updateCurrent(MeiUpdateRequest request) {
        UUID meiId = SecurityUtils.currentMeiId();
        Mei mei = meiRepository.findById(meiId)
                .orElseThrow(() -> new ApiException("MEI_NOT_FOUND", "MEI não encontrado", HttpStatus.NOT_FOUND));

        if (request.legalName() != null) mei.setLegalName(request.legalName());
        if (request.tradeName() != null) mei.setTradeName(request.tradeName());
        if (request.cnpj() != null) mei.setCnpj(request.cnpj());
        if (request.email() != null) mei.setEmail(request.email());
        if (request.phone() != null) mei.setPhone(request.phone());
        if (request.addressStreet() != null) mei.setAddressStreet(request.addressStreet());
        if (request.addressNumber() != null) mei.setAddressNumber(request.addressNumber());
        if (request.addressCity() != null) mei.setAddressCity(request.addressCity());
        if (request.addressState() != null) mei.setAddressState(request.addressState());
        if (request.addressZip() != null) mei.setAddressZip(request.addressZip());

        meiRepository.save(mei);
        return toResponse(mei);
    }

    private MeiResponse toResponse(Mei mei) {
        return new MeiResponse(
                mei.getId(),
                mei.getLegalName(),
                mei.getTradeName(),
                mei.getCnpj(),
                mei.getEmail(),
                mei.getPhone(),
                mei.getAddressStreet(),
                mei.getAddressNumber(),
                mei.getAddressCity(),
                mei.getAddressState(),
                mei.getAddressZip()
        );
    }
}

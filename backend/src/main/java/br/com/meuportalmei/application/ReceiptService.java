package br.com.meuportalmei.application;

import br.com.meuportalmei.api.receipt.dto.ReceiptCreateRequest;
import br.com.meuportalmei.api.receipt.dto.ReceiptResponse;
import br.com.meuportalmei.domain.receipt.Receipt;
import br.com.meuportalmei.domain.receipt.ReceiptRepository;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.UUID;

@Service
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final DocumentNumberService documentNumberService;
    private final PlanLimitService planLimitService;
    private final PdfDocumentService pdfDocumentService;

    public ReceiptService(
            ReceiptRepository receiptRepository,
            DocumentNumberService documentNumberService,
            PlanLimitService planLimitService,
            PdfDocumentService pdfDocumentService) {
        this.receiptRepository = receiptRepository;
        this.documentNumberService = documentNumberService;
        this.planLimitService = planLimitService;
        this.pdfDocumentService = pdfDocumentService;
    }

    @Transactional
    public ReceiptResponse create(ReceiptCreateRequest request) {
        UUID meiId = SecurityUtils.currentMeiId();
        planLimitService.assertWithinLimit(
                meiId,
                PlanLimitService.RECEIPTS_PER_MONTH,
                () -> receiptRepository.countByMeiIdAndIssuedAtBetween(
                        meiId, PlanLimitService.monthStart(), PlanLimitService.monthEnd())
        );

        Receipt receipt = new Receipt();
        receipt.setMeiId(meiId);
        receipt.setNumber(documentNumberService.nextNumber(meiId, DocumentNumberService.RECEIPT, "REC"));
        receipt.setPayerName(request.payerName().trim());
        receipt.setPayerDocument(request.payerDocument());
        receipt.setDescription(request.description().trim());
        receipt.setAmount(request.amount().setScale(2, RoundingMode.HALF_UP));
        receipt.setPaymentMethod(request.paymentMethod());
        receipt.setIssuedAt(request.issuedAt());
        receiptRepository.save(receipt);
        return toResponse(receipt);
    }

    @Transactional(readOnly = true)
    public ReceiptResponse get(UUID id) {
        return toResponse(requireOwned(id));
    }

    @Transactional(readOnly = true)
    public Page<ReceiptResponse> list(Pageable pageable) {
        return receiptRepository.findByMeiIdOrderByIssuedAtDesc(SecurityUtils.currentMeiId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public byte[] pdf(UUID id) {
        return pdfDocumentService.generateReceiptPdf(requireOwned(id));
    }

    private Receipt requireOwned(UUID id) {
        return receiptRepository.findByIdAndMeiId(id, SecurityUtils.currentMeiId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Recibo não encontrado", HttpStatus.NOT_FOUND));
    }

    private ReceiptResponse toResponse(Receipt r) {
        return new ReceiptResponse(
                r.getId(), r.getNumber(), r.getPayerName(), r.getPayerDocument(), r.getDescription(),
                r.getAmount(), r.getPaymentMethod(), r.getIssuedAt(), r.getCreatedAt()
        );
    }
}

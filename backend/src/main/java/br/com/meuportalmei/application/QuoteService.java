package br.com.meuportalmei.application;

import br.com.meuportalmei.api.quote.dto.QuoteCreateRequest;
import br.com.meuportalmei.api.quote.dto.QuoteItemRequest;
import br.com.meuportalmei.api.quote.dto.QuoteItemResponse;
import br.com.meuportalmei.api.quote.dto.QuoteResponse;
import br.com.meuportalmei.domain.quote.Quote;
import br.com.meuportalmei.domain.quote.QuoteItem;
import br.com.meuportalmei.domain.quote.QuoteRepository;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class QuoteService {

    private static final Set<String> STATUSES = Set.of("DRAFT", "SENT", "APPROVED", "REJECTED", "EXPIRED");

    private final QuoteRepository quoteRepository;
    private final DocumentNumberService documentNumberService;
    private final PlanLimitService planLimitService;
    private final PdfDocumentService pdfDocumentService;

    public QuoteService(
            QuoteRepository quoteRepository,
            DocumentNumberService documentNumberService,
            PlanLimitService planLimitService,
            PdfDocumentService pdfDocumentService) {
        this.quoteRepository = quoteRepository;
        this.documentNumberService = documentNumberService;
        this.planLimitService = planLimitService;
        this.pdfDocumentService = pdfDocumentService;
    }

    @Transactional
    public QuoteResponse create(QuoteCreateRequest request) {
        UUID meiId = SecurityUtils.currentMeiId();
        LocalDate start = PlanLimitService.monthStart();
        LocalDate endExclusive = PlanLimitService.monthEnd().plusDays(1);
        OffsetDateTime from = start.atStartOfDay().atOffset(ZoneOffset.of("-03:00"));
        OffsetDateTime to = endExclusive.atStartOfDay().atOffset(ZoneOffset.of("-03:00"));

        planLimitService.assertWithinLimit(
                meiId,
                PlanLimitService.QUOTES_PER_MONTH,
                () -> quoteRepository.countByMeiIdAndCreatedAtBetween(meiId, from, to)
        );

        Quote quote = new Quote();
        quote.setMeiId(meiId);
        quote.setNumber(documentNumberService.nextNumber(meiId, DocumentNumberService.QUOTE, "ORC"));
        quote.setStatus("DRAFT");
        applyRequest(quote, request);
        quoteRepository.save(quote);
        return toResponse(quote);
    }

    @Transactional(readOnly = true)
    public QuoteResponse get(UUID id) {
        return toResponse(requireOwned(id));
    }

    @Transactional(readOnly = true)
    public Page<QuoteResponse> list(String status, Pageable pageable) {
        UUID meiId = SecurityUtils.currentMeiId();
        Page<Quote> page = (status == null || status.isBlank())
                ? quoteRepository.findByMeiIdOrderByCreatedAtDesc(meiId, pageable)
                : quoteRepository.findByMeiIdAndStatusOrderByCreatedAtDesc(meiId, status.toUpperCase(), pageable);
        return page.map(this::toResponse);
    }

    @Transactional
    public QuoteResponse updateStatus(UUID id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!STATUSES.contains(normalized)) {
            throw new ApiException("INVALID_STATUS", "Status inválido", HttpStatus.BAD_REQUEST);
        }
        Quote quote = requireOwned(id);
        quote.setStatus(normalized);
        return toResponse(quote);
    }

    @Transactional(readOnly = true)
    public byte[] pdf(UUID id) {
        Quote quote = requireOwned(id);
        return pdfDocumentService.generateQuotePdf(quote);
    }

    private Quote requireOwned(UUID id) {
        return quoteRepository.findByIdAndMeiId(id, SecurityUtils.currentMeiId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Orçamento não encontrado", HttpStatus.NOT_FOUND));
    }

    private void applyRequest(Quote quote, QuoteCreateRequest request) {
        quote.setClientName(request.clientName().trim());
        quote.setClientEmail(request.clientEmail());
        quote.setClientPhone(request.clientPhone());
        quote.setClientDocument(request.clientDocument());
        quote.setValidUntil(request.validUntil());
        quote.setNotes(request.notes());
        quote.setDiscountAmount(request.discountAmount() == null ? BigDecimal.ZERO : request.discountAmount());

        quote.clearItems();
        BigDecimal subtotal = BigDecimal.ZERO;
        int order = 0;
        for (QuoteItemRequest itemReq : request.items()) {
            QuoteItem item = new QuoteItem();
            item.setDescription(itemReq.description().trim());
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(itemReq.unitPrice().setScale(2, RoundingMode.HALF_UP));
            BigDecimal line = itemReq.quantity().multiply(itemReq.unitPrice()).setScale(2, RoundingMode.HALF_UP);
            item.setTotalPrice(line);
            item.setSortOrder(order++);
            quote.addItem(item);
            subtotal = subtotal.add(line);
        }
        BigDecimal total = subtotal.subtract(quote.getDiscountAmount()).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        quote.setTotalAmount(total);
    }

    private QuoteResponse toResponse(Quote q) {
        List<QuoteItemResponse> items = q.getItems().stream()
                .map(i -> new QuoteItemResponse(
                        i.getId(), i.getDescription(), i.getQuantity(), i.getUnitPrice(), i.getTotalPrice(), i.getSortOrder()))
                .toList();
        return new QuoteResponse(
                q.getId(), q.getNumber(), q.getStatus(), q.getClientName(), q.getClientEmail(),
                q.getClientPhone(), q.getClientDocument(), q.getValidUntil(), q.getNotes(),
                q.getDiscountAmount(), q.getTotalAmount(), items, q.getCreatedAt(), q.getUpdatedAt()
        );
    }
}

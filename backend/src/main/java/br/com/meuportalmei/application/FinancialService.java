package br.com.meuportalmei.application;

import br.com.meuportalmei.api.finance.dto.FinancialEntryRequest;
import br.com.meuportalmei.api.finance.dto.FinancialEntryResponse;
import br.com.meuportalmei.api.finance.dto.FinancialSummaryResponse;
import br.com.meuportalmei.domain.finance.FinancialEntry;
import br.com.meuportalmei.domain.finance.FinancialEntryRepository;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@Service
public class FinancialService {

    private static final Set<String> TYPES = Set.of("REVENUE", "EXPENSE");

    private final FinancialEntryRepository repository;
    private final PlanLimitService planLimitService;

    @Value("${app.mei.annual-revenue-limit:}")
    private String annualRevenueLimitConfig;

    public FinancialService(FinancialEntryRepository repository, PlanLimitService planLimitService) {
        this.repository = repository;
        this.planLimitService = planLimitService;
    }

    @Transactional
    public FinancialEntryResponse create(FinancialEntryRequest request) {
        UUID meiId = SecurityUtils.currentMeiId();
        planLimitService.assertWithinLimit(
                meiId,
                PlanLimitService.FINANCIAL_ENTRIES_PER_MONTH,
                () -> repository.countActiveInPeriod(meiId, PlanLimitService.monthStart(), PlanLimitService.monthEnd())
        );

        FinancialEntry entry = new FinancialEntry();
        entry.setMeiId(meiId);
        apply(entry, request);
        repository.save(entry);
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public FinancialEntryResponse get(UUID id) {
        return toResponse(requireOwned(id));
    }

    @Transactional(readOnly = true)
    public Page<FinancialEntryResponse> list(String type, LocalDate from, LocalDate to, Pageable pageable) {
        String normalized = (type == null || type.isBlank()) ? null : type.trim().toUpperCase();
        return repository.search(SecurityUtils.currentMeiId(), normalized, from, to, pageable).map(this::toResponse);
    }

    @Transactional
    public FinancialEntryResponse update(UUID id, FinancialEntryRequest request) {
        FinancialEntry entry = requireOwned(id);
        apply(entry, request);
        return toResponse(entry);
    }

    @Transactional
    public void delete(UUID id) {
        FinancialEntry entry = requireOwned(id);
        entry.setDeletedAt(OffsetDateTime.now());
    }

    @Transactional(readOnly = true)
    public FinancialSummaryResponse summary(LocalDate from, LocalDate to) {
        UUID meiId = SecurityUtils.currentMeiId();
        LocalDate effectiveFrom = from != null ? from : PlanLimitService.monthStart();
        LocalDate effectiveTo = to != null ? to : PlanLimitService.monthEnd();

        BigDecimal revenue = repository.sumByType(meiId, "REVENUE", effectiveFrom, effectiveTo);
        BigDecimal expense = repository.sumByType(meiId, "EXPENSE", effectiveFrom, effectiveTo);
        BigDecimal result = revenue.subtract(expense).setScale(2, RoundingMode.HALF_UP);

        LocalDate yearStart = LocalDate.of(LocalDate.now(PlanLimitService.ZONE).getYear(), 1, 1);
        LocalDate yearEnd = LocalDate.of(LocalDate.now(PlanLimitService.ZONE).getYear(), 12, 31);
        BigDecimal ytd = repository.sumByType(meiId, "REVENUE", yearStart, yearEnd);

        BigDecimal annualLimit = null;
        if (annualRevenueLimitConfig != null && !annualRevenueLimitConfig.isBlank()) {
            annualLimit = new BigDecimal(annualRevenueLimitConfig.trim());
        }

        return new FinancialSummaryResponse(
                new FinancialSummaryResponse.Period(effectiveFrom, effectiveTo),
                revenue, expense, result, ytd, annualLimit, "BRL"
        );
    }

    private void apply(FinancialEntry entry, FinancialEntryRequest request) {
        String type = request.type().trim().toUpperCase();
        if (!TYPES.contains(type)) {
            throw new ApiException("INVALID_TYPE", "Tipo deve ser REVENUE ou EXPENSE", HttpStatus.BAD_REQUEST);
        }
        entry.setType(type);
        entry.setCategory(request.category());
        entry.setAmount(request.amount().setScale(2, RoundingMode.HALF_UP));
        entry.setEntryDate(request.entryDate());
        entry.setPaymentDate(request.paymentDate());
        entry.setDescription(request.description());
        entry.setQuoteId(request.quoteId());
        entry.setReceiptId(request.receiptId());
    }

    private FinancialEntry requireOwned(UUID id) {
        return repository.findByIdAndMeiIdAndDeletedAtIsNull(id, SecurityUtils.currentMeiId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Lançamento não encontrado", HttpStatus.NOT_FOUND));
    }

    private FinancialEntryResponse toResponse(FinancialEntry e) {
        return new FinancialEntryResponse(
                e.getId(), e.getType(), e.getCategory(), e.getAmount(), e.getEntryDate(), e.getPaymentDate(),
                e.getDescription(), e.getQuoteId(), e.getReceiptId(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}

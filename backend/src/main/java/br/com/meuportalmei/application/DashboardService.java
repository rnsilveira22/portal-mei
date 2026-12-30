package br.com.meuportalmei.application;

import br.com.meuportalmei.api.dashboard.dto.DashboardResponse;
import br.com.meuportalmei.domain.finance.FinancialEntryRepository;
import br.com.meuportalmei.domain.quote.QuoteRepository;
import br.com.meuportalmei.domain.receipt.ReceiptRepository;
import br.com.meuportalmei.domain.user.UserRepository;
import br.com.meuportalmei.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final FinancialEntryRepository financialEntryRepository;
    private final QuoteRepository quoteRepository;
    private final ReceiptRepository receiptRepository;
    private final PlanService planService;

    public DashboardService(
            UserRepository userRepository,
            FinancialEntryRepository financialEntryRepository,
            QuoteRepository quoteRepository,
            ReceiptRepository receiptRepository,
            PlanService planService) {
        this.userRepository = userRepository;
        this.financialEntryRepository = financialEntryRepository;
        this.quoteRepository = quoteRepository;
        this.receiptRepository = receiptRepository;
        this.planService = planService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse get() {
        UUID meiId = SecurityUtils.currentMeiId();
        UUID userId = SecurityUtils.currentUserId();
        String name = userRepository.findById(userId).map(u -> u.getName()).orElse("");

        LocalDate from = PlanLimitService.monthStart();
        LocalDate to = PlanLimitService.monthEnd();
        BigDecimal revenue = financialEntryRepository.sumByType(meiId, "REVENUE", from, to);
        BigDecimal expense = financialEntryRepository.sumByType(meiId, "EXPENSE", from, to);
        BigDecimal result = revenue.subtract(expense).setScale(2, RoundingMode.HALF_UP);

        LocalDate yearStart = LocalDate.of(LocalDate.now(PlanLimitService.ZONE).getYear(), 1, 1);
        LocalDate yearEnd = LocalDate.of(LocalDate.now(PlanLimitService.ZONE).getYear(), 12, 31);
        BigDecimal ytd = financialEntryRepository.sumByType(meiId, "REVENUE", yearStart, yearEnd);

        OffsetDateTime qFrom = from.atStartOfDay().atOffset(ZoneOffset.of("-03:00"));
        OffsetDateTime qTo = to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.of("-03:00"));
        long quotes = quoteRepository.countByMeiIdAndCreatedAtBetween(meiId, qFrom, qTo);
        long receipts = receiptRepository.countByMeiIdAndIssuedAtBetween(meiId, from, to);

        return new DashboardResponse(
                name, revenue, expense, result, ytd, quotes, receipts, planService.getCurrentPlan()
        );
    }
}

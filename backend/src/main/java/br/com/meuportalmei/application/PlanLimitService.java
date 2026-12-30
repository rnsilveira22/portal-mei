package br.com.meuportalmei.application;

import br.com.meuportalmei.domain.plan.PlanLimit;
import br.com.meuportalmei.domain.plan.PlanLimitRepository;
import br.com.meuportalmei.domain.plan.Subscription;
import br.com.meuportalmei.domain.plan.SubscriptionRepository;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import java.util.function.LongSupplier;

@Service
public class PlanLimitService {

    public static final String QUOTES_PER_MONTH = "QUOTES_PER_MONTH";
    public static final String RECEIPTS_PER_MONTH = "RECEIPTS_PER_MONTH";
    public static final String FINANCIAL_ENTRIES_PER_MONTH = "FINANCIAL_ENTRIES_PER_MONTH";
    public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private final SubscriptionRepository subscriptionRepository;
    private final PlanLimitRepository planLimitRepository;

    public PlanLimitService(SubscriptionRepository subscriptionRepository, PlanLimitRepository planLimitRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planLimitRepository = planLimitRepository;
    }

    @Transactional(readOnly = true)
    public void assertWithinLimit(UUID meiId, String resource, LongSupplier currentUsage) {
        String planCode = subscriptionRepository
                .findFirstByMeiIdAndStatusOrderByStartedAtDesc(meiId, "ACTIVE")
                .map(Subscription::getPlanCode)
                .orElse("FREE");

        Integer limit = planLimitRepository.findByPlanCode(planCode).stream()
                .filter(l -> resource.equals(l.getResource()))
                .map(PlanLimit::getLimitValue)
                .findFirst()
                .orElse(null);

        if (limit == null) {
            return; // unlimited
        }

        long used = currentUsage.getAsLong();
        if (used >= limit) {
            throw new ApiException(
                    "PLAN_LIMIT_REACHED",
                    "Limite do plano atingido para " + resource + " neste mês (" + used + "/" + limit + ").",
                    HttpStatus.UNPROCESSABLE_ENTITY
            );
        }
    }

    public static LocalDate monthStart() {
        return LocalDate.now(ZONE).withDayOfMonth(1);
    }

    public static LocalDate monthEnd() {
        return LocalDate.now(ZONE).withDayOfMonth(LocalDate.now(ZONE).lengthOfMonth());
    }
}

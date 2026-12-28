package br.com.meuportalmei.application;

import br.com.meuportalmei.api.plan.dto.CurrentPlanResponse;
import br.com.meuportalmei.api.plan.dto.PlanLimitDto;
import br.com.meuportalmei.domain.plan.PlanLimit;
import br.com.meuportalmei.domain.plan.PlanLimitRepository;
import br.com.meuportalmei.domain.plan.Subscription;
import br.com.meuportalmei.domain.plan.SubscriptionRepository;
import br.com.meuportalmei.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PlanService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanLimitRepository planLimitRepository;

    public PlanService(SubscriptionRepository subscriptionRepository, PlanLimitRepository planLimitRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planLimitRepository = planLimitRepository;
    }

    @Transactional(readOnly = true)
    public CurrentPlanResponse getCurrentPlan() {
        UUID meiId = SecurityUtils.currentMeiId();
        String planCode = subscriptionRepository
                .findFirstByMeiIdAndStatusOrderByStartedAtDesc(meiId, "ACTIVE")
                .map(Subscription::getPlanCode)
                .orElse("FREE");

        List<PlanLimit> limits = planLimitRepository.findByPlanCode(planCode);
        List<PlanLimitDto> dtos = limits.stream()
                .map(l -> new PlanLimitDto(l.getResource(), l.getLimitValue(), 0))
                .toList();

        return new CurrentPlanResponse(planCode, dtos);
    }
}

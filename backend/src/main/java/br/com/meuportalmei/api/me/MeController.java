package br.com.meuportalmei.api.me;

import br.com.meuportalmei.api.mei.dto.MeiResponse;
import br.com.meuportalmei.api.plan.dto.CurrentPlanResponse;
import br.com.meuportalmei.application.MeiService;
import br.com.meuportalmei.application.PlanService;
import br.com.meuportalmei.security.SecurityUtils;
import br.com.meuportalmei.security.UserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final MeiService meiService;
    private final PlanService planService;

    public MeController(MeiService meiService, PlanService planService) {
        this.meiService = meiService;
        this.planService = planService;
    }

    @GetMapping
    public Map<String, Object> me() {
        UserPrincipal user = SecurityUtils.currentUser();
        MeiResponse mei = meiService.getCurrent();
        CurrentPlanResponse plan = planService.getCurrentPlan();
        return Map.of(
                "userId", user.getUserId(),
                "email", user.getUsername(),
                "mei", mei,
                "plan", plan
        );
    }
}

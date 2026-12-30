package br.com.meuportalmei.api.plan;

import br.com.meuportalmei.api.plan.dto.CurrentPlanResponse;
import br.com.meuportalmei.application.PlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/current")
    public CurrentPlanResponse current() {
        return planService.getCurrentPlan();
    }
}

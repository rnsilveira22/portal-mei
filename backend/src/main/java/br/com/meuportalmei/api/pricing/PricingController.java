package br.com.meuportalmei.api.pricing;

import br.com.meuportalmei.api.pricing.dto.PricingCalculateRequest;
import br.com.meuportalmei.api.pricing.dto.PricingCalculateResponse;
import br.com.meuportalmei.application.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calculate")
    public PricingCalculateResponse calculate(@Valid @RequestBody PricingCalculateRequest request) {
        return pricingService.calculate(request);
    }
}

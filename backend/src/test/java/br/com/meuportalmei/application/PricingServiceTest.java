package br.com.meuportalmei.application;

import br.com.meuportalmei.api.pricing.dto.PricingCalculateRequest;
import br.com.meuportalmei.shared.exception.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingServiceTest {

    private final PricingService service = new PricingService();

    @Test
    void margin_20_percent_on_100_is_125() {
        var result = service.calculate(new PricingCalculateRequest(
                new BigDecimal("100.00"), "MARGIN", new BigDecimal("20")));
        assertThat(result.suggestedPrice()).isEqualByComparingTo("125.00");
        assertThat(result.method()).isEqualTo("MARGIN");
    }

    @Test
    void markup_20_percent_on_100_is_120() {
        var result = service.calculate(new PricingCalculateRequest(
                new BigDecimal("100.00"), "MARKUP", new BigDecimal("20")));
        assertThat(result.suggestedPrice()).isEqualByComparingTo("120.00");
    }

    @Test
    void margin_100_or_more_throws() {
        assertThatThrownBy(() -> service.calculate(new PricingCalculateRequest(
                new BigDecimal("100"), "MARGIN", new BigDecimal("100"))))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void negative_percent_throws() {
        assertThatThrownBy(() -> service.calculate(new PricingCalculateRequest(
                new BigDecimal("100"), "MARKUP", new BigDecimal("-1"))))
                .isInstanceOf(ApiException.class);
    }
}

package br.com.meuportalmei.application;

import br.com.meuportalmei.api.pricing.dto.PricingCalculateRequest;
import br.com.meuportalmei.api.pricing.dto.PricingCalculateResponse;
import br.com.meuportalmei.shared.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Service
public class PricingService {

    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);
    private static final int MONEY_SCALE = 2;
    private static final int PERCENT_SCALE = 4;

    public PricingCalculateResponse calculate(PricingCalculateRequest request) {
        BigDecimal cost = request.cost();
        BigDecimal percent = request.percent();

        if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException("INVALID_COST", "Custo deve ser maior ou igual a zero", HttpStatus.BAD_REQUEST);
        }
        if (percent == null || percent.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException("INVALID_PERCENT", "Percentual deve ser maior ou igual a zero", HttpStatus.BAD_REQUEST);
        }

        String method = request.method() == null ? "MARGIN" : request.method().trim().toUpperCase();
        BigDecimal suggested;
        BigDecimal otherPercent;

        if ("MARGIN".equals(method)) {
            if (percent.compareTo(new BigDecimal("100")) >= 0) {
                throw new ApiException("INVALID_MARGIN", "Margem deve ser menor que 100%", HttpStatus.BAD_REQUEST);
            }
            BigDecimal factor = BigDecimal.ONE.subtract(percent.movePointLeft(2), MC);
            if (factor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ApiException("INVALID_MARGIN", "Margem inválida para cálculo", HttpStatus.BAD_REQUEST);
            }
            suggested = cost.divide(factor, MC).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            otherPercent = markupFromPrice(cost, suggested);
        } else if ("MARKUP".equals(method)) {
            suggested = cost.multiply(BigDecimal.ONE.add(percent.movePointLeft(2), MC), MC)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            otherPercent = marginFromPrice(cost, suggested);
        } else {
            throw new ApiException("INVALID_METHOD", "Método deve ser MARGIN ou MARKUP", HttpStatus.BAD_REQUEST);
        }

        BigDecimal marginAmount = suggested.subtract(cost).setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new PricingCalculateResponse(
                method,
                cost.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                percent.setScale(PERCENT_SCALE, RoundingMode.HALF_UP),
                suggested,
                otherPercent,
                new PricingCalculateResponse.Breakdown(
                        cost.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                        marginAmount,
                        suggested
                )
        );
    }

    private BigDecimal marginFromPrice(BigDecimal cost, BigDecimal price) {
        if (price.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
        }
        return price.subtract(cost).divide(price, MC).movePointRight(2)
                .setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal markupFromPrice(BigDecimal cost, BigDecimal price) {
        if (cost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
        }
        return price.subtract(cost).divide(cost, MC).movePointRight(2)
                .setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
    }
}

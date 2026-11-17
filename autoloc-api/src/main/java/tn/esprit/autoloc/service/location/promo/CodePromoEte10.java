package tn.esprit.autoloc.service.location.promo;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** ETE10 : -10 %. */
@Component
public class CodePromoEte10 implements ICodePromo {

    private static final BigDecimal COEFFICIENT = new BigDecimal("0.90");

    @Override
    public String code() {
        return "ETE10";
    }

    @Override
    public BigDecimal appliquer(BigDecimal montant) {
        return montant.multiply(COEFFICIENT);
    }
}

package tn.esprit.autoloc.service.location.promo;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** RENTREE : -15 %. */
@Component
public class CodePromoRentree implements ICodePromo {

    private static final BigDecimal COEFFICIENT = new BigDecimal("0.85");

    @Override
    public String code() {
        return "RENTREE";
    }

    @Override
    public BigDecimal appliquer(BigDecimal montant) {
        return montant.multiply(COEFFICIENT);
    }
}

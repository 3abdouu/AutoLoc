package tn.esprit.autoloc.service.location.promo;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** BIENVENUE : 20 DT de réduction. */
@Component
public class CodePromoBienvenue implements ICodePromo {

    private static final BigDecimal REDUCTION = BigDecimal.valueOf(20);

    @Override
    public String code() {
        return "BIENVENUE";
    }

    @Override
    public BigDecimal appliquer(BigDecimal montant) {
        return montant.subtract(REDUCTION);
    }
}

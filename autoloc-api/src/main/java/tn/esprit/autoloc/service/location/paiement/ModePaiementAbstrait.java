package tn.esprit.autoloc.service.location.paiement;

import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Partie commune aux modes de paiement : la date vient du Clock injecté (Atelier 7, mission 2),
 * chaque sous-classe ne précise que son mode, ses frais et son message.
 */
public abstract class ModePaiementAbstrait implements IModePaiementStrategy {

    private final Clock clock;

    protected ModePaiementAbstrait(Clock clock) {
        this.clock = clock;
    }

    /** Taux de frais appliqué au montant (0.01 = 1 %). */
    protected BigDecimal tauxFrais() {
        return BigDecimal.ZERO;
    }

    protected abstract void executer(BigDecimal montant);

    @Override
    public Paiement payer(BigDecimal montant) {
        BigDecimal total = montant.multiply(BigDecimal.ONE.add(tauxFrais())).setScale(2, RoundingMode.HALF_UP);
        executer(total);
        Paiement paiement = new Paiement();
        paiement.setModePaiement(mode());
        paiement.setDatePaiement(LocalDate.now(clock));
        paiement.setMontant(total);
        return paiement;
    }
}

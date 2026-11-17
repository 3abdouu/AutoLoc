package tn.esprit.autoloc.service.location.paiement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.time.Clock;

@Slf4j
@Component
public class PaiementCarte extends ModePaiementAbstrait implements IRemboursable {

    public PaiementCarte(Clock clock) {
        super(clock);
    }

    @Override
    public ModePaiement mode() {
        return ModePaiement.CARTE;
    }

    @Override
    protected BigDecimal tauxFrais() {
        return new BigDecimal("0.01");
    }

    @Override
    protected void executer(BigDecimal montant) {
        log.info("Débit de la carte bancaire (1 % de frais) : {} DT", montant);
    }

    @Override
    public void rembourser(Paiement paiement) {
        log.info("Remboursement CARTE de {} DT (paiement {})", paiement.getMontant(), paiement.getIdPaiement());
    }
}

package tn.esprit.autoloc.service.location.paiement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.time.Clock;

@Slf4j
@Component
public class PaiementWallet extends ModePaiementAbstrait implements IRemboursable {

    public PaiementWallet(Clock clock) {
        super(clock);
    }

    @Override
    public ModePaiement mode() {
        return ModePaiement.WALLET;
    }

    @Override
    protected BigDecimal tauxFrais() {
        return new BigDecimal("0.02");
    }

    @Override
    protected void executer(BigDecimal montant) {
        log.info("Débit du portefeuille électronique (2 % de frais) : {} DT", montant);
    }

    @Override
    public void rembourser(Paiement paiement) {
        log.info("Remboursement WALLET de {} DT (paiement {})", paiement.getMontant(), paiement.getIdPaiement());
    }
}

package tn.esprit.autoloc.service.location.paiement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;
import java.time.Clock;

@Slf4j
@Component
public class PaiementVirement extends ModePaiementAbstrait implements IRemboursable {

    public PaiementVirement(Clock clock) {
        super(clock);
    }

    @Override
    public ModePaiement mode() {
        return ModePaiement.VIREMENT;
    }


    @Override
    protected void executer(BigDecimal montant) {
        log.info("Attente du virement : {} DT", montant);
    }

    @Override
    public void rembourser(Paiement paiement) {
        log.info("Remboursement VIREMENT de {} DT (paiement {})", paiement.getMontant(), paiement.getIdPaiement());
    }
}

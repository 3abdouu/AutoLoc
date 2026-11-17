package tn.esprit.autoloc.service.location.paiement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;

/** Implémentation validée : on ne la modifie plus (Atelier 7, mission 5). */
@Service
@RequiredArgsConstructor
public class PaiementProcessorImpl implements IPaiementProcessor {

    private final ModePaiementFactory modePaiementFactory;

    @Override
    public Paiement payer(ModePaiement mode, BigDecimal montant) {
        return modePaiementFactory.strategie(mode).payer(montant);
    }
}

package tn.esprit.autoloc.service.location.paiement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;

/**
 * Atelier 7 (mission 5) — patron Decorator : même interface que PaiementProcessorImpl,
 * il l'enveloppe et ajoute la journalisation (mode, montant, durée) sans la modifier.
 *
 * Deux beans implémentent désormais IPaiementProcessor : sans précision, Spring échoue au
 * démarrage (NoUniqueBeanDefinitionException). @Primary désigne le décorateur comme choix
 * par défaut pour tous les clients ; @Qualifier lui injecte, à lui seul, l'implémentation réelle.
 */
@Slf4j
@Primary
@Service
public class PaiementProcessorChronometre implements IPaiementProcessor {

    private final IPaiementProcessor delegue;

    public PaiementProcessorChronometre(@Qualifier("paiementProcessorImpl") IPaiementProcessor delegue) {
        this.delegue = delegue;
    }

    @Override
    public Paiement payer(ModePaiement mode, BigDecimal montant) {
        long debut = System.nanoTime();
        try {
            return delegue.payer(mode, montant);
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            log.info("[PAIEMENT] mode={} montant={} durée={} ms", mode, montant, dureeMs);
        }
    }
}

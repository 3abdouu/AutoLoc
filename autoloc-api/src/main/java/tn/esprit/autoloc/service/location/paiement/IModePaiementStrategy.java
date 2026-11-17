package tn.esprit.autoloc.service.location.paiement;

import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;

/**
 * Atelier 6 (mission 2) — une classe par mode de paiement : ajouter WALLET (ou un futur mode)
 * = ajouter une classe, sans rouvrir le code existant (Open/Closed). Patron Strategy.
 */
public interface IModePaiementStrategy {

    ModePaiement mode();

    Paiement payer(BigDecimal montant);
}

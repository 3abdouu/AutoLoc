package tn.esprit.autoloc.service.location.paiement;

import tn.esprit.autoloc.domain.Paiement;

/**
 * Atelier 6 (mission 3) — capacité séparée de IModePaiementStrategy.
 * Mettre rembourser() dans l'interface commune obligerait PaiementEspeces à lever
 * UnsupportedOperationException : il ne serait plus substituable (LSP) et dépendrait
 * d'une méthode qu'il n'utilise pas (ISP). Seuls les modes remboursables implémentent IRemboursable.
 */
public interface IRemboursable {

    void rembourser(Paiement paiement);
}

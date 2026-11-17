package tn.esprit.autoloc.service.location.paiement;

import tn.esprit.autoloc.domain.Paiement;

public interface IRemboursementService {

    /** @throws IllegalArgumentException si le mode du paiement n'est pas remboursable (espèces) */
    void rembourser(Paiement paiement);
}

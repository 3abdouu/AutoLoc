package tn.esprit.autoloc.service.location;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;

/**
 * Remplace LocationManager.confirmerReservation : orchestre les services spécialisés
 * (disponibilité, tarification, paiement) puis publie ContratConfirmeEvent.
 */
public interface IConfirmationReservationService {

    Contrat confirmer(Long reservationId, ModePaiement mode, String codePromo, String canal);
}

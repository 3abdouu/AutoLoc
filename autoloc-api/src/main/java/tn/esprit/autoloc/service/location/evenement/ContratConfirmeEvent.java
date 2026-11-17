package tn.esprit.autoloc.service.location.evenement;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;

/**
 * Atelier 7 (mission 4) — patron Observer : la confirmation publie cet événement
 * (ApplicationEventPublisher) sans savoir qui l'écoute. Chaque destinataire est un
 * @EventListener indépendant ; en ajouter un ne demande pas de rouvrir la confirmation.
 */
public record ContratConfirmeEvent(Contrat contrat, Client client, String canal) {
}

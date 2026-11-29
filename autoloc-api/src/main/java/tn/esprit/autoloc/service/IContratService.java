package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDetailsDTO;
import tn.esprit.autoloc.domain.Paiement;

import java.util.List;

public interface IContratService {

    Contrat createContrat(Contrat contrat);

    Contrat getContratById(Long idContrat);

    Contrat updateContrat(Long idContrat, Contrat contrat);

    void deleteContrat(Long idContrat);

    List<Contrat> getAllContrats();

    // ---- Atelier 8 : Reservation 1 --- 1 Contrat, composition Contrat 1 <>--- * Paiement ----

    /** Établit le contrat (et ses paiements, en cascade) d'une réservation qui n'en a pas encore. */
    Contrat creerContrat(Long idReservation, Contrat contrat);

    Contrat ajouterPaiement(Long idContrat, Paiement paiement);

    /** Retire le paiement du contrat : orphanRemoval le supprime de la base. */
    void retirerPaiement(Long idContrat, Long idPaiement);

    // DTO statique : conversion manuelle Entité -> DTO
    ContratDetailsDTO getDetailsContrat(Long idContrat);

    List<ContratDetailsDTO> getDetailsContrats();
}

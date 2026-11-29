package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDetailsDTO;

import java.util.List;

/**
 * Service en lecture seule (Atelier 5) : un paiement n'existe qu'à l'intérieur de son contrat
 * (composition, cascade = ALL). On le crée, le modifie et le supprime via le Contrat.
 */
public interface IPaiementService {

    Paiement getPaiementById(Long idPaiement);

    List<Paiement> getAllPaiements();

    // DTO statique : conversion manuelle Entité -> DTO
    PaiementDetailsDTO getDetailsPaiement(Long idPaiement);

    List<PaiementDetailsDTO> getDetailsPaiements();
}

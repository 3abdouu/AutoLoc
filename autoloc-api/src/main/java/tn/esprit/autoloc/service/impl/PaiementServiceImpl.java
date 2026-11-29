package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.PaiementDetailsDTO;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;

    @Override
    @Transactional(readOnly = true)
    public Paiement getPaiementById(Long idPaiement) {
        return paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", idPaiement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Paiement> getAllPaiements() {
        return paiementRepository.findAll();
    }

    // ---------------------------------------------------------------- DTO statique

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional(readOnly = true)
    public PaiementDetailsDTO getDetailsPaiement(Long idPaiement) {
        Paiement paiement = getPaiementById(idPaiement);

        // Conversion Entité -> DTO
        return convertToDto(paiement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDetailsDTO> getDetailsPaiements() {
        return getAllPaiements().stream()
                .map(this::convertToDto)
                .toList();
    }

    private PaiementDetailsDTO convertToDto(Paiement paiement) {
        PaiementDetailsDTO dto = new PaiementDetailsDTO();
        // Changement du montant et de la date
        dto.setMontant(paiement.getMontant() + " DT");
        dto.setDatePaiement(paiement.getDatePaiement().format(FORMAT_DATE));
        dto.setModePaiement(paiement.getModePaiement().name());

        // Paiement -> Contrat -> Reservation -> Client
        Client client = paiement.getContrat().getReservation().getClient();
        dto.setClient(client.getPrenom() + " " + client.getNom());

        return dto;
    }
}

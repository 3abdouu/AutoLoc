package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDetailsDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IPaiementRepository paiementRepository;

    /** POST /api/contrats : la réservation est désignée dans le corps ; même règles que creerContrat. */
    @Override
    @Transactional
    public Contrat createContrat(Contrat contrat) {
        Regles.obligatoire(contrat.getReservation(), "reservation");
        Regles.obligatoire(contrat.getReservation().getIdReservation(), "reservation.idReservation");
        return creerContrat(contrat.getReservation().getIdReservation(), contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public Contrat getContratById(Long idContrat) {
        return contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", idContrat));
    }

    @Override
    @Transactional
    public Contrat updateContrat(Long idContrat, Contrat contrat) {
        Contrat existant = getContratById(idContrat);
        valider(contrat);
        // on ne recopie que les attributs modifiables : les paiements et la réservation sont conservés
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());
        return contratRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteContrat(Long idContrat) {
        Contrat contrat = getContratById(idContrat);
        contrat.getReservation().retirerContrat();
        // cascade REMOVE : DELETE des paiements puis du contrat
        contratRepository.delete(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }

    // ---------------------------------------------------------------- Atelier 8

    @Override
    @Transactional
    public Contrat creerContrat(Long idReservation, Contrat contrat) {
        Regles.sansIdentifiant(contrat.getIdContrat());
        valider(contrat);
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));
        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException("La réservation " + idReservation + " a déjà un contrat ("
                    + reservation.getContrat().getIdContrat() + ")");
        }
        List<Paiement> paiements = contrat.getPaiements() == null ? List.of() : List.copyOf(contrat.getPaiements());
        contrat.setPaiements(new ArrayList<>());
        reservation.etablirContrat(contrat);
        Contrat cree = contratRepository.save(contrat); // INSERT contrat
        // composition : chaque paiement est validé puis ajouté (INSERT en cascade). Si l'un est invalide,
        // l'exception annule toute la transaction, y compris l'INSERT du contrat déjà envoyé (rollback).
        for (Paiement paiement : paiements) {
            ajouter(cree, paiement);
        }
        return cree;
    }

    @Override
    @Transactional
    public Contrat ajouterPaiement(Long idContrat, Paiement paiement) {
        Contrat contrat = getContratById(idContrat);
        ajouter(contrat, paiement);
        return contratRepository.saveAndFlush(contrat); // flush : le nouveau paiement reçoit son identifiant
    }

    @Override
    @Transactional
    public void retirerPaiement(Long idContrat, Long idPaiement) {
        Contrat contrat = getContratById(idContrat);
        Paiement paiement = paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", idPaiement));
        if (!Objects.equals(paiement.getContrat().getIdContrat(), idContrat)) {
            throw new IllegalArgumentException("Le paiement " + idPaiement + " n'appartient pas au contrat " + idContrat);
        }
        contrat.removePaiement(paiement); // orphanRemoval : DELETE FROM paiement au commit
    }

    private void ajouter(Contrat contrat, Paiement paiement) {
        Regles.sansIdentifiant(paiement.getIdPaiement());
        Regles.positifOuNul(paiement.getMontant(), "paiements.montant");
        Regles.obligatoire(paiement.getModePaiement(), "paiements.modePaiement");
        if (paiement.getDatePaiement() == null) {
            paiement.setDatePaiement(LocalDate.now());
        }
        contrat.addPaiement(paiement);
        contratRepository.flush(); // INSERT du paiement maintenant : l'ordre des requêtes est visible dans les logs
    }

    private void valider(Contrat contrat) {
        Regles.obligatoire(contrat.getDateSignature(), "dateSignature");
        Regles.positifOuNul(contrat.getMontantTotal(), "montantTotal");
    }

    // ---------------------------------------------------------------- DTO statique

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional(readOnly = true)
    public ContratDetailsDTO getDetailsContrat(Long idContrat) {
        Contrat contrat = getContratById(idContrat);

        // Conversion Entité -> DTO
        return convertToDto(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDetailsDTO> getDetailsContrats() {
        return getAllContrats().stream()
                .map(this::convertToDto)
                .toList();
    }

    private ContratDetailsDTO convertToDto(Contrat contrat) {
        ContratDetailsDTO dto = new ContratDetailsDTO();
        // Changement de la date et du montant
        dto.setDateSignature(contrat.getDateSignature().format(FORMAT_DATE));
        dto.setMontantTotal(contrat.getMontantTotal() + " DT");
        dto.setEtat(contrat.isValide() ? "VALIDE" : "NON VALIDE");

        // Champs provenant de la réservation liée (et de son client / véhicule)
        Reservation reservation = contrat.getReservation();
        dto.setClient(reservation.getClient().getPrenom() + " " + reservation.getClient().getNom());
        dto.setVehicule(reservation.getVehicule().getMarque() + " " + reservation.getVehicule().getModele());
        dto.setPeriode(reservation.getDateDebut().format(FORMAT_DATE) + " - " + reservation.getDateFin().format(FORMAT_DATE));
        dto.setNombrePaiements(contrat.getPaiements().size());

        return dto;
    }
}

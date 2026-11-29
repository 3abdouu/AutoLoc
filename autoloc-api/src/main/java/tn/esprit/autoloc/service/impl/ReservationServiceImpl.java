package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationDetailsDTO;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public Reservation createReservation(Reservation reservation) {
        Regles.sansIdentifiant(reservation.getIdReservation());
        valider(reservation);
        Regles.obligatoire(reservation.getClient(), "client");
        Regles.obligatoire(reservation.getVehicule(), "vehicule");
        if (reservation.getStatut() == null) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Reservation getReservationById(Long idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));
    }

    @Override
    @Transactional
    public Reservation updateReservation(Long idReservation, Reservation reservation) {
        Reservation existante = getReservationById(idReservation);
        valider(reservation);
        // attributs simples : le client et le véhicule d'une réservation ne changent pas
        existante.setDateDebut(reservation.getDateDebut());
        existante.setDateFin(reservation.getDateFin());
        if (reservation.getStatut() != null) {
            existante.setStatut(reservation.getStatut());
        }
        return reservationRepository.save(existante);
    }

    @Override
    @Transactional
    public void deleteReservation(Long idReservation) {
        reservationRepository.delete(getReservationById(idReservation));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    @Transactional
    public Reservation creerReservation(Long idClient, Long idVehicule, Reservation reservation) {
        Regles.sansIdentifiant(reservation.getIdReservation());
        valider(reservation);
        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client", idClient));
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
        if (reservation.getStatut() == null) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        client.addReservation(reservation);   // synchronise Client.reservations et Reservation.client
        vehicule.addReservation(reservation); // synchronise Vehicule.reservations et Reservation.vehicule
        return reservationRepository.save(reservation);
    }

    private void valider(Reservation reservation) {
        Regles.obligatoire(reservation.getDateDebut(), "dateDebut");
        Regles.obligatoire(reservation.getDateFin(), "dateFin");
        Regles.finApresDebut(reservation.getDateDebut(), reservation.getDateFin());
    }

    // ---------------------------------------------------------------- DTO statique

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional(readOnly = true)
    public ReservationDetailsDTO getDetailsReservation(Long idReservation) {
        Reservation reservation = getReservationById(idReservation);

        // Conversion Entité -> DTO (dans la transaction : client et véhicule sont LAZY)
        return convertToDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDetailsDTO> getDetailsReservations() {
        return reservationRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    private ReservationDetailsDTO convertToDto(Reservation reservation) {
        ReservationDetailsDTO dto = new ReservationDetailsDTO();

        // Changement des dates : LocalDate -> String "dd/MM/yyyy"
        dto.setDateDebut(reservation.getDateDebut().format(FORMAT_DATE));
        dto.setDateFin(reservation.getDateFin().format(FORMAT_DATE));
        dto.setStatut(reservation.getStatut().name());

        // Champs provenant d'autres entités : on ne garde que ce qui est utile à l'affichage
        Client client = reservation.getClient();
        dto.setClient(client.getPrenom() + " " + client.getNom());

        Vehicule vehicule = reservation.getVehicule();
        dto.setVehicule(vehicule.getMarque() + " " + vehicule.getModele()
                + " (" + vehicule.getImmatriculation() + ")");

        return dto;
    }
}

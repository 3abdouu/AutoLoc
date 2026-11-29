package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationDetailsDTO;

import java.util.List;

public interface IReservationService {

    Reservation createReservation(Reservation reservation);

    Reservation getReservationById(Long idReservation);

    Reservation updateReservation(Long idReservation, Reservation reservation);

    void deleteReservation(Long idReservation);

    List<Reservation> getAllReservations();

    // Atelier 8 (complémentaire) : réservation pour un client et un véhicule donnés
    Reservation creerReservation(Long idClient, Long idVehicule, Reservation reservation);

    // DTO statique : conversion manuelle Entité -> DTO
    ReservationDetailsDTO getDetailsReservation(Long idReservation);

    List<ReservationDetailsDTO> getDetailsReservations();
}

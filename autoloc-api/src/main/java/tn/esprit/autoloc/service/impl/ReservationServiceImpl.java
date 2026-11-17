package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IReservationService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;

    @Override
    public Reservation createReservation(Reservation reservation) {
        Regles.sansIdentifiant(reservation.getIdReservation());
        valider(reservation);
        if (reservation.getStatut() == null) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation getReservationById(Long idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));
    }

    @Override
    public Reservation updateReservation(Long idReservation, Reservation reservation) {
        Reservation existante = getReservationById(idReservation);
        valider(reservation);
        existante.setDateDebut(reservation.getDateDebut());
        existante.setDateFin(reservation.getDateFin());
        if (reservation.getStatut() != null) {
            existante.setStatut(reservation.getStatut());
        }
        existante.setClient(reservation.getClient());
        existante.setVehicule(reservation.getVehicule());
        return reservationRepository.save(existante);
    }

    @Override
    public void deleteReservation(Long idReservation) {
        reservationRepository.delete(getReservationById(idReservation));
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    private void valider(Reservation reservation) {
        Regles.obligatoire(reservation.getDateDebut(), "dateDebut");
        Regles.obligatoire(reservation.getDateFin(), "dateFin");
        Regles.finApresDebut(reservation.getDateDebut(), reservation.getDateFin());
        Regles.obligatoire(reservation.getClient(), "client");
        Regles.obligatoire(reservation.getVehicule(), "vehicule");
    }
}

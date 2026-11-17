package tn.esprit.autoloc.service.location.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.location.IDisponibiliteService;

@Service
@RequiredArgsConstructor
public class DisponibiliteServiceImpl implements IDisponibiliteService {

    private final IReservationRepository reservationRepository;

    @Override
    public boolean estDisponible(Reservation reservation) {
        return !reservationRepository.existeChevauchement(
                reservation.getVehicule().getIdVehicule(), reservation.getIdReservation(),
                reservation.getDateDebut(), reservation.getDateFin());
    }
}

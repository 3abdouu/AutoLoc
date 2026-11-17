package tn.esprit.autoloc.service.location;

import tn.esprit.autoloc.domain.Reservation;

/** Bloc 1 de LocationManager : le véhicule est-il libre sur la période de la réservation ? */
public interface IDisponibiliteService {

    boolean estDisponible(Reservation reservation);
}

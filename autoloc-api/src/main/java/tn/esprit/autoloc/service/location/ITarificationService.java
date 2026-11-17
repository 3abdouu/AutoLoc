package tn.esprit.autoloc.service.location;

import tn.esprit.autoloc.domain.Reservation;

import java.math.BigDecimal;

/**
 * Blocs 2 et 3 de LocationManager (tarif de base + remises), isolés pour être réutilisés
 * par le simulateur de prix sans réserver, payer ni notifier (Atelier 6, mission 1 — SRP).
 */
public interface ITarificationService {

    BigDecimal calculerMontant(Reservation reservation, String codePromo);
}

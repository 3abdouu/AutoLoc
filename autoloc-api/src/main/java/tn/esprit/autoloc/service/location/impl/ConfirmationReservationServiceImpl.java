package tn.esprit.autoloc.service.location.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.location.IConfirmationReservationService;
import tn.esprit.autoloc.service.location.IDisponibiliteService;
import tn.esprit.autoloc.service.location.ITarificationService;
import tn.esprit.autoloc.service.location.evenement.ContratConfirmeEvent;
import tn.esprit.autoloc.service.location.paiement.IPaiementProcessor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Chaque dépendance est une interface injectée par constructeur (DIP) : on peut changer
 * la tarification, ajouter un mode de paiement ou un destinataire sans toucher cette classe.
 */
@Service
@RequiredArgsConstructor
public class ConfirmationReservationServiceImpl implements IConfirmationReservationService {

    private final IReservationService reservationService;
    private final IContratService contratService;
    private final IDisponibiliteService disponibiliteService;
    private final ITarificationService tarificationService;
    private final IPaiementProcessor paiementProcessor; // @Primary : le décorateur chronométré
    private final ApplicationEventPublisher evenements;
    private final Clock clock;

    @Override
    @Transactional
    public Contrat confirmer(Long reservationId, ModePaiement mode, String codePromo, String canal) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException("La réservation " + reservationId + " est déjà confirmée");
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new IllegalArgumentException("La réservation " + reservationId + " est annulée");
        }
        if (!disponibiliteService.estDisponible(reservation)) {
            throw new IllegalArgumentException("Véhicule indisponible sur cette période");
        }

        BigDecimal montant = tarificationService.calculerMontant(reservation, codePromo);
        Paiement paiement = paiementProcessor.payer(mode, montant);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now(clock));
        contrat.setMontantTotal(paiement.getMontant());
        contrat.setValide(true);
        contrat.setReservation(reservation);
        contrat.addPaiement(paiement);
        Contrat cree = contratService.createContrat(contrat);

        reservation.setStatut(StatutReservation.CONFIRMEE);
        evenements.publishEvent(new ContratConfirmeEvent(cree, reservation.getClient(), canal));
        return cree;
    }
}

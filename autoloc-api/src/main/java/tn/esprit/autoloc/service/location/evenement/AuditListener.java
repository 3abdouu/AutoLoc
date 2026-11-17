package tn.esprit.autoloc.service.location.evenement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Trace d'audit de chaque confirmation. */
@Slf4j
@Component
public class AuditListener {

    @EventListener
    public void surContratConfirme(ContratConfirmeEvent event) {
        log.info("[AUDIT] Réservation {} confirmée -> contrat {} (client {})",
                event.contrat().getReservation().getIdReservation(), event.contrat().getIdContrat(), event.client().getIdClient());
    }
}

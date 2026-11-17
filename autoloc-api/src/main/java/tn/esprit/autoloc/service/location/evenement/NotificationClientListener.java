package tn.esprit.autoloc.service.location.evenement;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.service.location.notification.INotificationService;

/** Prévient le client sur le canal choisi. */
@Component
@RequiredArgsConstructor
public class NotificationClientListener {

    private final INotificationService notificationService;

    @EventListener
    public void surContratConfirme(ContratConfirmeEvent event) {
        notificationService.notifier(event.client(), event.canal(),
                "Contrat " + event.contrat().getIdContrat() + " confirmé, montant " + event.contrat().getMontantTotal() + " DT");
    }
}

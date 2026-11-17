package tn.esprit.autoloc.service.location.notification;

import tn.esprit.autoloc.domain.Client;

/**
 * Atelier 6 (mission 5) — abstraction d'un canal d'envoi (DIP) : la confirmation ne dépend plus
 * de SmtpClient / SmsGateway. Ajouter WhatsApp = ajouter une classe ; tester sans envoyer de
 * vrais messages = injecter un faux canal.
 */
public interface INotificationCanal {

    /** Nom du canal : EMAIL, SMS, WHATSAPP... */
    String canal();

    void envoyer(Client client, String message);
}

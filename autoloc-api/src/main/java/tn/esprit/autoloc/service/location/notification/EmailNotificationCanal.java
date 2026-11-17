package tn.esprit.autoloc.service.location.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.location.legacy.SmtpClient;

/** Adaptateur : expose l'ancien SmtpClient derrière INotificationCanal. */
@Component
public class EmailNotificationCanal implements INotificationCanal {

    private final SmtpClient smtpClient;

    public EmailNotificationCanal(@Value("${autoloc.smtp.host:smtp.autoloc.tn}") String host,
                                  @Value("${autoloc.smtp.port:25}") int port) {
        this.smtpClient = new SmtpClient(host, port);
    }

    @Override
    public String canal() {
        return "EMAIL";
    }

    @Override
    public void envoyer(Client client, String message) {
        smtpClient.send(client.getEmail(), message);
    }
}

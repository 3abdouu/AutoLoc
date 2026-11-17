package tn.esprit.autoloc.service.location.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.location.legacy.SmsGateway;

/** Adaptateur : expose l'ancienne SmsGateway derrière INotificationCanal. */
@Component
public class SmsNotificationCanal implements INotificationCanal {

    private final SmsGateway smsGateway;

    public SmsNotificationCanal(@Value("${autoloc.sms.url:https://sms.autoloc.tn}") String url) {
        this.smsGateway = new SmsGateway(url);
    }

    @Override
    public String canal() {
        return "SMS";
    }

    @Override
    public void envoyer(Client client, String message) {
        smsGateway.send(client.getTelephone(), message);
    }
}

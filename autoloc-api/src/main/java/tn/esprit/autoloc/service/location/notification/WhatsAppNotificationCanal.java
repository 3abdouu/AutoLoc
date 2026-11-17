package tn.esprit.autoloc.service.location.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;

/** Nouveau canal (simulé) : ajouté sans modifier ni la confirmation ni les autres canaux. */
@Slf4j
@Component
public class WhatsAppNotificationCanal implements INotificationCanal {

    @Override
    public String canal() {
        return "WHATSAPP";
    }

    @Override
    public void envoyer(Client client, String message) {
        log.info("[WHATSAPP] -> {} : {}", client.getTelephone(), message);
    }
}

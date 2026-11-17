package tn.esprit.autoloc.service.location.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Choisit le canal demandé parmi ceux que Spring a trouvés (List<INotificationCanal>).
 * Si le fournisseur est en panne (exception), on se rabat sur l'e-mail.
 */
@Slf4j
@Service
public class NotificationServiceImpl implements INotificationService {

    private static final String CANAL_SECOURS = "EMAIL";

    private final Map<String, INotificationCanal> canaux;

    public NotificationServiceImpl(List<INotificationCanal> canaux) {
        this.canaux = canaux.stream()
                .collect(Collectors.toUnmodifiableMap(c -> c.canal().toUpperCase(Locale.ROOT), Function.identity()));
    }

    @Override
    public void notifier(Client client, String canal, String message) {
        if (canal == null || canal.isBlank()) {
            return; // aucune notification demandée
        }
        INotificationCanal choisi = canaux.get(canal.trim().toUpperCase(Locale.ROOT));
        if (choisi == null) {
            throw new IllegalArgumentException("Canal de notification inconnu : " + canal + " (disponibles : " + canaux.keySet() + ")");
        }
        try {
            choisi.envoyer(client, message);
        } catch (RuntimeException panne) {
            INotificationCanal secours = canaux.get(CANAL_SECOURS);
            if (secours == null || secours == choisi) {
                throw panne;
            }
            log.warn("Canal {} en panne ({}), envoi par {}", choisi.canal(), panne.getMessage(), CANAL_SECOURS);
            secours.envoyer(client, message);
        }
    }
}

package tn.esprit.autoloc.service.location.notification;

import tn.esprit.autoloc.domain.Client;

public interface INotificationService {

    void notifier(Client client, String canal, String message);
}

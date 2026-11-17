# Atelier 6 — Du code spaghetti au Clean Code : principes SOLID

Point de départ : `autoloc-api/src/main/java/tn/esprit/autoloc/service/LocationManager.java` (fourni, avec `service/location/legacy/SmtpClient` et `SmsGateway`). Seuls les accesseurs ont été adaptés à notre modèle (`getIdReservation()`, `TypeClient`, `BigDecimal`, et `c.setReservation(r)` car la FK est obligatoire).
Solution : package `service/location`, exposée par `LocationRestController` (`/api/locations/simulation` et `/api/locations/confirmation`).

## Schéma de la solution

```mermaid
classDiagram
    LocationRestController --> ITarificationService
    LocationRestController --> IConfirmationReservationService
    IConfirmationReservationService <|.. ConfirmationReservationServiceImpl
    ConfirmationReservationServiceImpl --> IDisponibiliteService
    ConfirmationReservationServiceImpl --> ITarificationService
    ConfirmationReservationServiceImpl --> IPaiementProcessor
    ConfirmationReservationServiceImpl --> IContratService
    ConfirmationReservationServiceImpl ..> ContratConfirmeEvent : publie
    IPaiementProcessor <|.. PaiementProcessorImpl
    PaiementProcessorImpl --> ModePaiementFactory
    ModePaiementFactory --> "*" IModePaiementStrategy
    IModePaiementStrategy <|.. PaiementCarte
    IModePaiementStrategy <|.. PaiementVirement
    IModePaiementStrategy <|.. PaiementEspeces
    IModePaiementStrategy <|.. PaiementWallet
    IRemboursable <|.. PaiementCarte
    IRemboursable <|.. PaiementVirement
    IRemboursable <|.. PaiementWallet
    INotificationService <|.. NotificationServiceImpl
    NotificationServiceImpl --> "*" INotificationCanal
    INotificationCanal <|.. EmailNotificationCanal
    INotificationCanal <|.. SmsNotificationCanal
    INotificationCanal <|.. WhatsAppNotificationCanal
    EmailNotificationCanal --> SmtpClient
    SmsNotificationCanal --> SmsGateway
```

Les six blocs de `confirmerReservation` deviennent : 1 `IDisponibiliteService`, 2+3 `ITarificationService`, 4 `IPaiementProcessor` + stratégies, 5 `IContratService`, 6 `INotificationService` (déclenché par un événement, cf. Atelier 7).

## Mission 1 — Le simulateur de prix → **S**RP (responsabilité unique)

- **Problème** : le calcul du prix (blocs 2-3) est enfermé dans une méthode qui réserve, paie, crée le contrat et notifie. On ne peut pas l'appeler seul : il faudrait le copier-coller.
- **Principe** : une classe ne doit avoir qu'**une seule raison de changer**. LocationManager change si le marketing change les remises, si la banque change, si le fournisseur SMS change…
- **Après** : `ITarificationService` / `TarificationServiceImpl` ne font que le calcul. La confirmation et le simulateur (`GET /api/locations/simulation`) appellent la même méthode : aucune duplication, aucun paiement, aucune notification lors d'une simulation.

## Mission 2 — Le portefeuille électronique → **O**CP (ouvert/fermé)

- **Problème** : chaque nouveau mode de paiement oblige à rouvrir la chaîne de `if/else` du bloc 4 au milieu d'un code qui marche (c'est ainsi que les remises VIP ont été cassées).
- **Principe** : le code doit être **ouvert à l'extension, fermé à la modification**.
- **Après** : une classe par mode (`IModePaiementStrategy`). WALLET = la classe `PaiementWallet` (2 % de frais) + la constante dans l'enum ; Spring la découvre (`@Component`) et `ModePaiementFactory` la range dans sa table. Aucune classe existante n'est modifiée pour les trois prochains modes.

## Mission 3 — Le remboursement → **L**SP (substitution de Liskov), avec ISP

- **Évaluation de la proposition du stagiaire** : `PaiementEspeces.rembourser()` qui lève `UnsupportedOperationException` viole le contrat de l'interface : un code qui manipule un `IModePaiement` et appelle `rembourser()` plante selon l'objet réel. Les espèces ne sont **pas substituables** aux autres modes.
- **Principe (LSP)** : toute implémentation doit pouvoir remplacer son type parent sans surprise pour l'appelant.
- **Amélioration** : `rembourser()` sort de l'interface commune vers `IRemboursable`, implémentée seulement par `PaiementCarte`, `PaiementVirement`, `PaiementWallet`. `RemboursementServiceImpl` demande à la factory `remboursable(mode)` : pour ESPECES il répond proprement « remboursement impossible » (400) au lieu d'une exception technique.

## Mission 4 — Les trois écrans de l'agence → **I**SP (ségrégation des interfaces)

- **Pourquoi les trois équipes sont touchées** : `IGestionLocationService` regroupe des méthodes de trois métiers. Chaque écran dépend de toute l'interface : modifier `genererRapportMensuel` change le type dont dépend l'écran réservation, qui doit être recompilé et retesté.
- **Principe** : aucun client ne doit dépendre de méthodes qu'il n'utilise pas.
- **Solution** : découper en interfaces par usage. Dans le projet : `IConfirmationReservationService` (confirmer), `ITarificationService` (calculerMontant), `IDisponibiliteService` (estDisponible) ; à créer de la même manière quand les écrans arriveront :

```java
public interface IReservationEcranService { Contrat confirmer(...); void annuler(Long reservationId); }
public interface IRapportService { byte[] genererRapportMensuel(int mois, int annee); }
public interface IPlanificationMaintenanceService { void planifierMaintenance(Long vehiculeId, LocalDate debut, LocalDate fin); }
```

## Mission 5 — Le fournisseur en panne → **D**IP (inversion des dépendances)

- **Problème** : le bloc 6 fait `new SmtpClient(...)` / `new SmsGateway(...)` : la logique métier dépend de classes techniques concrètes. Impossible de changer de fournisseur, d'ajouter WhatsApp ou de tester sans envoyer de vrais messages.
- **Principe** : les modules de haut niveau dépendent d'**abstractions**, pas de détails ; les détails sont injectés.
- **Après** : `INotificationCanal` (Email/SMS/WhatsApp adaptent les anciennes classes). `NotificationServiceImpl` reçoit la liste des canaux par injection et bascule sur l'e-mail si un canal lève une exception (fournisseur en panne). WhatsApp = une classe. En test : on fournit un faux `INotificationCanal` (ou un mock de `INotificationService`), aucun message n'est envoyé.

## Prompts de la phase de découverte

Assistant utilisé : Claude (Claude Code, dans le dépôt `AutoLoc`), avec les PDF des ateliers 5, 6 et 7 joints. Prompt recopié tel quel, fautes comprises.

| Prompt (tel quel) | Ce que nous en avons retenu | Ce que nous avons corrigé ou écarté, et pourquoi |
|---|---|---|
| 1. je vais t'envoyer l atelier 5/6/7 , et vous devez comparer avec mon code , si il y a qlq  chose qui nous manques , ajoute la | L'assistant a identifié les responsabilités mélangées dans `LocationManager.confirmerReservation` (6 blocs = 6 raisons de changer) et les a rattachées aux 5 principes : SRP (simulateur de prix → `ITarificationService`), OCP (un mode de paiement par classe, WALLET ajouté sans toucher l'existant), LSP/ISP (`rembourser()` sorti dans `IRemboursable`, l'espèce n'est plus obligée de lever `UnsupportedOperationException`), ISP (découpage de `IGestionLocationService` par écran), DIP (`INotificationCanal` injecté à la place de `new SmtpClient` / `new SmsGateway`, avec repli sur l'e-mail en cas de panne). Vérifié en lançant l'API : simulation 200, confirmation 201, collection Postman 72/72. | Les montants sont en `BigDecimal` (notre modèle) et non en `double` comme dans l'énoncé. Notre modèle n'avait pas de type de client : ajout de l'enum `TypeClient` dans `Client`. Dans `LocationManager`, en plus des accesseurs, il a fallu ajouter `c.setReservation(r)` car la réservation est obligatoire sur un contrat (sinon erreur SQL). Un code promo inconnu renvoie maintenant 400 au lieu d'être ignoré en silence comme dans le code d'origine. L'assistant a traité les 5 missions alors qu'une équipe n'en défend qu'une : nous gardons tout comme référence. Pour la mission 4, les interfaces par écran ne sont que proposées dans la note : les écrans rapports/maintenance n'existent pas encore. |

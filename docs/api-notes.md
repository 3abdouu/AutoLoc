# Atelier 5 — Notes sur l'API REST AutoLoc

Base URL : `http://localhost:8081/api` (port 8081 car le 8080 est pris par Oracle XML DB sur la machine ; préfixe `/api` défini une seule fois via `server.servlet.context-path`).
Documentation : `/api/swagger-ui.html` et `/api/v3/api-docs`. Tests : collection Postman `autoloc-api/postman/collections/AutoLoc API` (72 requêtes, 72 assertions).

## A. Endpoints

Les 404 viennent de `ResourceNotFoundException`, les 400 de `IllegalArgumentException` (ou d'un JSON illisible), les 409 d'une contrainte de la base (`DataIntegrityViolationException`), tous traduits par `GlobalExceptionHandler`. Le contrôleur ne produit jamais lui-même ces codes.

| Contrôleur | Verbe et route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| AgenceRestController | GET /api/agences | getAllAgences() | 200 | — |
| | GET /api/agences/{id} | getAgenceById(id) | 200 | 404 |
| | POST /api/agences | createAgence(a) | 201 | 400 |
| | PUT /api/agences/{id} | updateAgence(id, a) | 200 | 400, 404 |
| | DELETE /api/agences/{id} | deleteAgence(id) | 204 | 404, 409 |
| | GET /api/agences/recherche?ville= | getAllAgences() + filtre | 200 | — |
| ClientRestController | GET /api/clients | getAllClients() | 200 | — |
| | GET /api/clients/{id} | getClientById(id) | 200 | 404 |
| | POST /api/clients | createClient(c) | 201 | 400, 409 |
| | PUT /api/clients/{id} | updateClient(id, c) | 200 | 400, 404 |
| | DELETE /api/clients/{id} | deleteClient(id) | 204 | 404, 409 |
| | GET /api/clients/recherche?nom= | getAllClients() + filtre | 200 | — |
| EmployeRestController | GET /api/employes | getAllEmployes() | 200 | — |
| | GET /api/employes/{id} | getEmployeById(id) | 200 | 404 |
| | POST /api/employes | createEmploye(e) | 201 | 400 |
| | PUT /api/employes/{id} | updateEmploye(id, e) | 200 | 400, 404 |
| | DELETE /api/employes/{id} | deleteEmploye(id) | 204 | 404 |
| | GET /api/employes/role/{role} | getAllEmployes() + filtre | 200 | 400 |
| EquipementRestController | GET /api/equipements | getAllEquipements() | 200 | — |
| | GET /api/equipements/{id} | getEquipementById(id) | 200 | 404 |
| | POST /api/equipements | createEquipement(e) | 201 | 400, 409 |
| | PUT /api/equipements/{id} | updateEquipement(id, e) | 200 | 400, 404 |
| | DELETE /api/equipements/{id} | deleteEquipement(id) | 204 | 404, 409 |
| | GET /api/equipements/recherche?libelle= | getAllEquipements() + filtre | 200 | — |
| VehiculeRestController | GET /api/vehicules | getAllVehicules() | 200 | — |
| | GET /api/vehicules/{id} | getVehiculeById(id) | 200 | 404 |
| | POST /api/vehicules | createVehicule(v) | 201 | 400, 409 |
| | PUT /api/vehicules/{id} | updateVehicule(id, v) | 200 | 400, 404 |
| | DELETE /api/vehicules/{id} | deleteVehicule(id) | 204 | 404, 409 |
| | GET /api/vehicules/recherche?marque=&statut= | getAllVehicules() + filtre | 200 | 400 |
| | GET /api/vehicules/categorie/{categorie} | getAllVehicules() + filtre | 200 | 400 |
| | PATCH /api/vehicules/{id}/statut?statut= | getVehiculeById + updateVehicule | 200 | 400, 404 |
| | PATCH /api/vehicules/{id}/tarif?valeur= | getVehiculeById + updateVehicule | 200 | 400, 404 |
| | GET /api/vehicules/info | getAllVehicules() | 200 | — |
| ReservationRestController | GET /api/reservations | getAllReservations() | 200 | — |
| | GET /api/reservations/{id} | getReservationById(id) | 200 | 404 |
| | POST /api/reservations | createReservation(r) | 201 | 400 |
| | PUT /api/reservations/{id} | updateReservation(id, r) | 200 | 400, 404 |
| | DELETE /api/reservations/{id} | deleteReservation(id) | 204 | 404, 409 |
| | GET /api/reservations/statut/{statut} | getAllReservations() + filtre | 200 | 400 |
| | PATCH /api/reservations/{id}/statut?statut= | getReservationById + updateReservation | 200 | 400, 404 |
| ContratRestController | GET /api/contrats | getAllContrats() | 200 | — |
| | GET /api/contrats/{id} | getContratById(id) | 200 | 404 |
| | POST /api/contrats (avec ou sans `paiements`) | createContrat(c) | 201 | 400, 409 |
| | PUT /api/contrats/{id} | updateContrat(id, c) | 200 | 400, 404 |
| | DELETE /api/contrats/{id} (paiements supprimés en cascade) | deleteContrat(id) | 204 | 404 |
| | GET /api/contrats/filtre?valide= | getAllContrats() + filtre | 200 | — |
| | PATCH /api/contrats/{id}/valider | getContratById + updateContrat | 200 | 404 |
| PaiementRestController (lecture seule) | GET /api/paiements | getAllPaiements() | 200 | — |
| | GET /api/paiements/{id} | getPaiementById(id) | 200 | 404 |
| | GET /api/paiements/mode/{mode} | getAllPaiements() + filtre | 200 | 400 |
| | POST / PUT / DELETE /api/paiements… | — | — | 405 |
| MaintenanceRestController | GET /api/maintenances | getAllMaintenances() | 200 | — |
| | GET /api/maintenances/{id} | getMaintenanceById(id) | 200 | 404 |
| | POST /api/maintenances | createMaintenance(m) | 201 | 400 |
| | PUT /api/maintenances/{id} | updateMaintenance(id, m) | 200 | 400, 404 |
| | DELETE /api/maintenances/{id} | deleteMaintenance(id) | 204 | 404 |
| | GET /api/maintenances/en-cours | getAllMaintenances() + filtre | 200 | — |
| | PATCH /api/maintenances/{id}/cloturer?dateFin= | getMaintenanceById + updateMaintenance | 200 | 400, 404 |
| LocationRestController (Ateliers 6-7) | GET /api/locations/simulation?idReservation=&codePromo= | ITarificationService.calculerMontant | 200 | 400, 404 |
| | POST /api/locations/confirmation?idReservation=&modePaiement=&codePromo=&canal= | IConfirmationReservationService.confirmer | 201 | 400, 404 |

Règles 400 : identifiant fourni à la création ; attribut obligatoire vide (agence : nom/ville/adresse, client : nom/prénom/email/permis, équipement : libellé…) ; montant ou tarif négatif ; date de fin antérieure à la date de début (réservation, maintenance) ; association obligatoire manquante (agence, véhicule, client, réservation).

## B. Annotations Jackson

| Association | Annotation retenue | Justification |
|---|---|---|
| Contrat.paiements ↔ Paiement.contrat | `@JsonManagedReference("contrat-paiements")` / `@JsonBackReference("contrat-paiements")` | Composition (cascade ALL) : on crée le contrat **avec** ses paiements dans un seul JSON ; Jackson sérialise la liste et, à la lecture, renseigne `paiement.contrat` avec le contrat parent. |
| Agence.employes, Agence.vehicules, Client.reservations, Vehicule.reservations, Equipement.vehicules, Reservation.contrat | `@JsonIgnore` côté inverse | L'enfant est créé seul et désigne son parent par identifiant (`{"agence": {"idAgence": 1}}`) ; la liste inverse n'a rien à faire dans le JSON et provoquerait une boucle. Le côté propriétaire n'est pas annoté. |
| Toutes les entités | `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})` | Évite « No serializer found … ByteBuddyInterceptor » sur les proxys `@ManyToOne(fetch = LAZY)`. |

**`@JsonBackReference` vs `@JsonIgnore`** : les deux masquent la propriété à l'écriture, mais `@JsonBackReference` fonctionne en paire avec un `@JsonManagedReference` et Jackson **remplit** automatiquement la référence arrière lors de la désérialisation du parent (les paiements reçoivent leur contrat). `@JsonIgnore` ignore la propriété dans les deux sens : rien n'est lu ni écrit. C'est pour cela qu'on ne met pas `@JsonBackReference` sur `Reservation.client` : le client envoyé dans le corps du POST serait ignoré et la réservation créée sans client.

## C. Postman et Swagger

- **Postman** teste : requêtes rejouables, variables (`{{base_url}}`, `{{idContrat}}` mémorisé après le POST), assertions `pm.test(...)`, enchaînement de tout le scénario dans l'ordre. Exemple : le dossier « 11 - Suppressions » vérifie que `GET /paiements/{idPaiement}` renvoie 404 juste après `DELETE /contrats/{idContrat}`, ce qui prouve la cascade REMOVE ; « Créer un paiement (refusé - 405) » prouve la lecture seule.
- **Swagger UI** documente et explore : la description est générée depuis le code (toujours synchronisée), on voit les schémas des entités et les codes documentés par `@ApiResponse`. Exemple : la section Schemas montre que `Paiement` n'expose pas `contrat` (effet de `@JsonBackReference`), et « Try it out » sur `GET /contrats/{id}` avec 9999 affiche directement le corps d'erreur 404.

## D. Anomalies SonarQube for IDE

> À compléter / confirmer avec le résultat réel de « Analyze with SonarQube for IDE » sur `web.controller` (l'analyse n'a pas été lancée ici).

| Règle | Explication | Correction |
|---|---|---|
| java:S2208 — Wildcard imports should not be used | Les contrôleurs importaient `org.springframework.web.bind.annotation.*` : on ne voit plus d'où viennent les classes et un conflit de noms peut apparaître. | Imports explicites dans les 10 contrôleurs. |
| java:S1168 / mauvaise pratique — renvoyer `null` | `getXxxById` renvoyait `orElse(null)` : le contrôleur répondait 200 avec un corps vide au lieu de 404, et les PATCH plantaient en `NullPointerException` (500). | `orElseThrow(() -> new ResourceNotFoundException(...))` dans les services → 404. |
| java:S4684 — Persistent entities should not be used as arguments of @RequestMapping methods | Les entités JPA sont reçues/renvoyées directement (couplage API/base, risque de « mass assignment »). | Accepté volontairement à ce stade (cf. énoncé) ; les services ne recopient que les attributs modifiables. Corrigé au Chapitre 10 avec les DTO. |
| java:S6813 — Field dependency injection should be avoided | Injection par attribut (`@Autowired` sur un champ) : dépendance cachée, difficile à tester. | Contrôleurs et services : champ `final` + `@RequiredArgsConstructor` (constructeur). `LocationManager` (fourni, Atelier 6) la garde volontairement. |

## E. Questions de compréhension

1. **Le `DispatcherServlet`** reçoit toutes les requêtes (point d'entrée unique). Il interroge le `HandlerMapping`, qui retrouve la méthode à appeler à partir du verbe HTTP et de l'URL (`@RequestMapping` de la classe + `@GetMapping("/{id}")`… de la méthode), puis Jackson convertit le résultat en JSON.
2. **Dépendre de `IContratService`** : le contrôleur reste mince et ne connaît que le contrat du service (principe d'inversion des dépendances). Il ne touche pas au repository (la logique métier et les règles — 404, 400 — sont dans le service) et ne connaît pas l'implémentation : on peut la remplacer (ou la simuler dans un test) sans modifier le contrôleur. Spring injecte l'implémentation par le constructeur.
3. **201** signifie « ressource créée » (le corps contient l'identifiant généré), **204** « succès sans contenu » (après une suppression il n'y a rien à renvoyer). Une ressource absente est une erreur **du client** (il demande quelque chose qui n'existe pas) → 404 ; 500 signifierait une panne du serveur. `ResourceNotFoundException` + `GlobalExceptionHandler` font cette traduction.
4. **Paiement est une partie du Contrat** (composition, cascade ALL, orphanRemoval) : il naît, change et disparaît avec son contrat. Le contrôleur n'expose donc que des GET ; un `POST /api/paiements` reçoit **405 Method Not Allowed** (la route existe, mais pas pour ce verbe).
5. **Risques d'exposer les entités** : couplage du contrat de l'API au schéma de la base, champs internes visibles, boucles de sérialisation, proxys Hibernate, possibilité pour le client d'écrire des champs qu'il ne devrait pas toucher. `Contrat.paiements` est une **composition** : on veut lire et écrire la liste dans le JSON du contrat, donc `@JsonManagedReference`/`@JsonBackReference`. `Agence.vehicules` est une simple association : le véhicule est créé seul et désigne son agence, la liste n'a pas à être lue ni écrite → `@JsonIgnore`.

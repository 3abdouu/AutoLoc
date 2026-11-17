# Atelier 8 — Affectation, désaffectation et cascade

Code : méthodes de synchronisation dans `domain` (Agence, Vehicule, Client, Reservation, Contrat), opérations `@Transactional` dans `service.impl`, endpoints dans `web.controller`. Tests rejouables : dossier Postman « 11 - Affectations » (37 requêtes ; collection complète 109/109).

> Changement de schéma : pour pouvoir désaffecter un employé ou un véhicule sans le supprimer, `Employe.agence` et `Vehicule.agence` sont devenues facultatives. `ddl-auto=update` n'assouplit pas une contrainte existante : on a exécuté une fois
> `ALTER TABLE employe MODIFY agence_id BIGINT NULL;` et `ALTER TABLE vehicule MODIFY agence_id BIGINT NULL;`.

## 1. Relations traitées

| Relation | Type | Côté propriétaire (FK / table) | mappedBy | Cascade | orphanRemoval | Chargement | Opérations |
|---|---|---|---|---|---|---|---|
| Agence – Employe | OneToMany / ManyToOne | Employe (`employe.agence_id`, nullable) | `Agence.employes` → `"agence"` | aucune | non | LAZY des deux côtés | affecter, désaffecter, lister |
| Vehicule – Equipement | ManyToMany | Vehicule (table `vehicule_equipement`) | `Equipement.vehicules` → `"equipements"` | aucune | — | LAZY | affecter, retirer, lister |
| Reservation – Contrat | OneToOne | Contrat (`contrat.reservation_id`, unique, non null) | `Reservation.contrat` → `"reservation"` | aucune | non | LAZY côté Contrat, EAGER (par défaut) côté Reservation | établir le contrat (un seul) |
| Contrat – Paiement | OneToMany, composition | Paiement (`paiement.contrat_id`, non null) | `Contrat.paiements` → `"contrat"` | ALL | oui | LAZY | créer avec paiements, ajouter, retirer |
| Agence – Vehicule (compl.) | OneToMany / ManyToOne | Vehicule (`vehicule.agence_id`, nullable) | `Agence.vehicules` → `"agence"` | aucune | non | LAZY | ajouter dans une agence, affecter, désaffecter, transférer |
| Client, Vehicule – Reservation (compl.) | ManyToOne | Reservation (`client_id`, `vehicule_id`) | `Client.reservations`, `Vehicule.reservations` | aucune | non | LAZY | créer pour un client et un véhicule |
| Vehicule – Maintenance (compl.) | ManyToOne unidirectionnelle | Maintenance (`maintenance.vehicule_id`) | — | aucune | non | LAZY | planifier |

Méthodes de synchronisation (seul point d'écriture des collections) : `Agence.addEmploye/removeEmploye/addVehicule/removeVehicule`, `Vehicule.addEquipement/removeEquipement/addReservation`, `Client.addReservation`, `Reservation.etablirContrat/retirerContrat`, `Contrat.addPaiement/removePaiement`.

## 2. Endpoints ajoutés

| Méthode | URI | Service | Succès | Erreurs |
|---|---|---|---|---|
| POST | /api/agences/{idAgence}/employes/{idEmploye} | affecterEmploye | 200 | 400 déjà affecté, 404 |
| DELETE | /api/agences/{idAgence}/employes/{idEmploye} | desaffecterEmploye | 200 | 400 non affecté, 404 |
| GET | /api/agences/{idAgence}/employes | getEmployes (readOnly) | 200 | 404 |
| POST | /api/agences/{idAgence}/vehicules | ajouterVehicule (création + affectation) | 201 | 400, 404, 409 |
| POST | /api/agences/{idAgence}/vehicules/{idVehicule} | affecterVehicule | 200 | 400 déjà affecté, 404 |
| DELETE | /api/agences/{idAgence}/vehicules/{idVehicule} | desaffecterVehicule | 200 | 400 non affecté, 404 |
| POST | /api/vehicules/{id}/equipements/{idEquipement} | affecterEquipement | 200 | 400 déjà affecté, 404 |
| DELETE | /api/vehicules/{id}/equipements/{idEquipement} | desaffecterEquipement | 200 | 400 non affecté, 404 |
| GET | /api/vehicules/{id}/equipements | getEquipements (readOnly) | 200 | 404 |
| PUT | /api/vehicules/{id}/agence/{idAgence} | transfererVehicule | 200 | 400 même agence, 404 |
| POST | /api/vehicules/{id}/maintenances | planifierMaintenance | 201 | 400, 404 |
| POST | /api/reservations/{id}/contrat | creerContrat (avec paiements) | 201 | 400 second contrat ou paiement invalide, 404 |
| POST | /api/reservations/client/{idClient}/vehicule/{idVehicule} | creerReservation | 201 | 400, 404 |
| POST | /api/contrats/{id}/paiements | ajouterPaiement | 201 | 400, 404 |
| DELETE | /api/contrats/{id}/paiements/{idPaiement} | retirerPaiement | 204 | 400 autre contrat, 404 |

Les règles refusées lèvent `IllegalArgumentException` (400), les identifiants inexistants `ResourceNotFoundException` (404), traduits par `GlobalExceptionHandler`.

## 3. Résultats des dix scénarios

Relevés le 17/11/2026 sur l'API (`http://localhost:8081/api`), mêmes appels que dans Swagger UI.

| N° | Scénario | Code obtenu | Résultat observé | Capture |
|---|---|---|---|---|
| 1 | Affecter un employé, lire l'agence | 200 / 200 | `employe.agence.idAgence = 12` et l'employé figure dans `GET /agences/12/employes` | `docs/swagger/01.png` |
| 2 | Affecter deux fois | 400 | « L'employé 6 est déjà affecté à l'agence 12 », aucun SQL d'écriture | `docs/swagger/02.png` |
| 3 | Désaffecter, lire l'employé | 200 / 200 | l'employé existe, `"agence": null` | `docs/swagger/03.png` |
| 4 | Affecter puis retirer un équipement | 200 / 200 / 200 | ligne insérée puis supprimée dans `vehicule_equipement` ; `GET /equipements/6` → 200 | `docs/swagger/04.png` |
| 5 | Contrat avec trois paiements en un appel | 201 | 1 INSERT contrat puis 3 INSERT paiement | `docs/swagger/05.png` |
| 6 | Retirer un paiement | 204 | DELETE paiement ; `GET /paiements/15` → 404 | `docs/swagger/06.png` |
| 7 | Second contrat pour la même réservation | 400 | « La réservation 13 a déjà un contrat (13) » | `docs/swagger/07.png` |
| 8 | Supprimer le contrat | 204 | DELETE des 2 paiements restants puis du contrat | `docs/swagger/08.png` |
| 9 | 2e paiement invalide dans un contrat à 3 paiements | 400 | INSERT contrat + INSERT 1er paiement, puis rollback : 0 contrat en base | `docs/swagger/09.png` |
| 10 | Identifiant inexistant | 404 | « Agence introuvable avec l'identifiant 9999 », « Contrat introuvable … 9999 » | `docs/swagger/10.png` |

> Captures à réaliser dans Swagger UI (`/api/swagger-ui.html`) et à déposer dans `docs/swagger/`.

## 4. Requêtes SQL observées (scénarios 4, 5, 6, 9)

**Scénario 4 — ManyToMany**
```sql
insert into vehicule_equipement (vehicule_id, equipement_id) values (?, ?)   -- affecter
delete from vehicule_equipement where vehicule_id=?                          -- retirer
```
Seule la table de jointure est modifiée : aucune requête sur `equipement`, l'équipement est conservé. Le retrait supprime **toutes** les lignes du véhicule : la collection est une `List` (un *bag* pour Hibernate, sans identité de ligne), Hibernate la réécrit entièrement (DELETE puis INSERT des équipements restants ; ici il n'en restait aucun). Avec un `Set`, il ferait un DELETE ciblé `where vehicule_id=? and equipement_id=?`.

**Scénario 5 — cascade PERSIST**
```sql
insert into contrat (date_signature, montant_total, reservation_id, valide) values (?, ?, ?, ?)
insert into paiement (contrat_id, date_paiement, mode_paiement, montant) values (?, ?, ?, ?)   -- ×3
```
Un seul appel `save(contrat)` : les paiements sont insérés par la cascade, chacun avec la clé `contrat_id` du contrat qui vient d'être créé (d'où l'ordre contrat puis paiements).

**Scénario 6 — orphanRemoval**
```sql
delete from paiement where id_paiement=?
```
Le service n'appelle aucun `delete` : `contrat.removePaiement(p)` retire le paiement de la liste, et comme il ne peut pas exister sans contrat, `orphanRemoval = true` le supprime au commit.

**Scénario 9 — atomicité**
```sql
insert into contrat (...) values (?, ?, ?, ?)
insert into paiement (...) values (?, ?, ?, ?)   -- 1er paiement, valide
-- 2e paiement : montant -5 → IllegalArgumentException → rollback
```
Les deux INSERT ont bien été envoyés à MySQL, mais dans la transaction ouverte par `@Transactional`. L'exception (RuntimeException) déclenche le rollback : `select count(*) from contrat where reservation_id = 14` renvoie **0**, et la réservation peut ensuite recevoir un contrat valide (Postman, requête 21).

## 5. Questions

1. **Pourquoi synchroniser les deux côtés ?** En base, seul le côté propriétaire compte (c'est lui qui porte la FK). Mais en mémoire, dans la même transaction, l'autre côté resterait périmé : `agence.getEmployes()` ne contiendrait pas l'employé qu'on vient d'affecter, une réponse JSON ou une règle métier lirait un état faux. Et si l'on ne modifie que le côté inverse (`mappedBy`), rien n'est écrit en base. Les méthodes `add…/remove…` mettent à jour les deux côtés d'un seul geste.
2. **Désaffecter ou supprimer ?** Désaffecter supprime le **lien** (FK mise à NULL, ligne retirée de la table de jointure) ; les deux entités continuent d'exister (scénarios 3 et 4). Supprimer efface l'**entité**. Exception : dans une composition (Contrat – Paiement), retirer l'enfant revient à le supprimer (`orphanRemoval`), et supprimer le parent supprime ses enfants (`cascade REMOVE`).
3. **Que garantit `@Transactional` ?** Toutes les lectures et écritures de la méthode forment une seule unité : soit tout est validé au commit, soit tout est annulé sur une `RuntimeException` (scénario 9). Les entités chargées restent suivies pendant la transaction : leurs modifications sont écrites sans `save` (dirty checking, scénarios 1, 3, 4), et les collections LAZY peuvent être parcourues. `readOnly = true` sur les lectures indique qu'aucune écriture n'est attendue (pas de flush).
4. **Côté propriétaire du ManyToMany ?** `Vehicule.equipements`, porteur de `@JoinTable(name = "vehicule_equipement")` ; `Equipement.vehicules` est le côté inverse (`mappedBy = "equipements"`). Il en résulte la table de jointure `vehicule_equipement (vehicule_id, equipement_id)`, deux clés étrangères vers `vehicule` et `equipement`. Seules les modifications faites côté `Vehicule` sont écrites dans cette table.

## 6. Anomalies SonarQube for IDE

> À compléter avec le résultat réel de « Analyze with SonarQube for IDE » sur le code ajouté (l'analyse n'a pas été lancée ici). Points à vérifier en priorité :

| Règle probable | Où | Correction appliquée ou à appliquer |
|---|---|---|
| java:S1192 — chaîne littérale dupliquée | messages « Véhicule », « Agence » répétés dans les services | à extraire en constantes si Sonar le signale |
| java:S4684 — entité persistante en `@RequestBody` | `creerContrat`, `ajouterPaiement`, `planifierMaintenance` | accepté jusqu'aux DTO (Chapitre 10) ; les services ne recopient que les champs utiles |
| Code mort | anciens `setAgence/setEquipements` dans `update…` | supprimés : les liens passent uniquement par les opérations d'affectation |

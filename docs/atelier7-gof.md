# Atelier 7 — Du code propre au code évolutif : patrons GoF

Suite de l'Atelier 6 (types `ITarificationService`, `IModePaiementStrategy`, `IPaiementProcessor`, `INotificationService`, `IConfirmationReservationService` dans `service/location`). Montants en `BigDecimal` (notre modèle) au lieu de `double`.

## Mission 1 — Les prix qui se mélangent → **Singleton** (création)

- **Le bug** : un `@Service` est par défaut un bean de portée *singleton* : **une seule instance** pour toute l'application, partagée par tous les threads de Tomcat. L'attribut `dernierMontant` est donc partagé : la requête A écrit son prix, la requête B écrit le sien, A relit… le prix de B. Seul en test, il n'y a jamais deux threads en même temps, donc on ne le reproduit pas.
- **Corrections** :
  1. *(retenue)* bean **sans état** : le montant reste en variable locale (`TarificationServiceImpl` n'a qu'un attribut `final` rempli au démarrage puis seulement lu).
  2. `@Scope("request")` (ou prototype) : une instance par requête — fonctionne mais coûte une instance à chaque appel et masque le problème.
  3. Si un état partagé est vraiment nécessaire : type thread-safe (`AtomicLong`, `ConcurrentHashMap`) — c'est ce que fait `StatistiqueListener`.
- **Lien SOLID** : SRP — un service de calcul calcule ; « afficher le dernier prix » est la responsabilité de l'appelant (il reçoit la valeur de retour).

## Mission 2 — La date du 15 août → **Factory** (création) + injection d'un `Clock`

- **Problème** : `LocalDate.now()` en dur dans chaque classe = dépendance cachée à l'horloge système ; et `PaiementProcessorImpl` construisait lui-même la table mode → classe.
- **Solution** :
  - `config/HorlogeConfig` déclare un bean `java.time.Clock` ; toutes les dates passent par `LocalDate.now(clock)` (`ModePaiementAbstrait`, confirmation). Pour simuler le 15 août : `autoloc.date-simulee=2026-08-15` dans `application.properties`, ou `Clock.fixed(...)` dans un test.
  - `paiement/ModePaiementFactory` est le **seul endroit** qui associe un `ModePaiement` à sa stratégie. Spring fabrique les stratégies (`@Component`) et injecte la `List<IModePaiementStrategy>` dans la factory, qui construit une `EnumMap`.
- **Mécanisme Spring** : `@Bean`, injection par constructeur, injection d'une `List<Interface>` (toutes les implémentations).
- **Lien SOLID** : DIP (on dépend d'une horloge abstraite) et OCP (un nouveau mode n'oblige plus à toucher la table).

## Mission 3 — Un code promo par semaine → **Strategy** (comportement)

- **Ce qui change** d'un code à l'autre : son nom et son calcul. **Ce qui ne change pas** : la tarification qui retrouve le code et l'applique après les remises client.
- **Parties** : `promo/ICodePromo` (stratégie), `CodePromoBienvenue` (-20 DT), `CodePromoEte10` (-10 %), `CodePromoRentree` (-15 %) (stratégies concrètes), `TarificationServiceImpl` (contexte, reçoit la `List<ICodePromo>` et les indexe par code). Code inconnu → 400.
- **Ajouter un code** = une nouvelle classe `@Component`, sans modifier l'existant.
- **Lien SOLID** : OCP.

## Mission 4 — Le comptable veut être prévenu → **Observer** (comportement)

- **Problème** : la confirmation appelait directement `notificationService` ; chaque nouveau destinataire (comptable, statistique, audit) obligerait à la rouvrir.
- **Parties** : sujet = `ConfirmationReservationServiceImpl`, qui publie `evenement/ContratConfirmeEvent` via `ApplicationEventPublisher` ; observateurs = `NotificationClientListener`, `ComptabiliteListener`, `StatistiqueListener`, `AuditListener` (`@EventListener`). Le sujet ne connaît aucun observateur.
- **Mécanisme Spring** : événements applicatifs (`ApplicationEventPublisher` + `@EventListener`, synchrones et dans la même transaction ; `@TransactionalEventListener(phase = AFTER_COMMIT)` serait l'étape suivante pour ne prévenir qu'après validation en base).
- **Lien SOLID** : OCP (nouveau destinataire = nouvelle classe) et SRP (la confirmation ne fait plus que confirmer).

## Mission 5 — Chronométrer les paiements → **Decorator** (structure)

- **Solution** : `paiement/PaiementProcessorChronometre` implémente `IPaiementProcessor`, reçoit le vrai `PaiementProcessorImpl` et l'enveloppe : il mesure la durée, délègue, puis journalise `mode`, `montant`, `durée`. `PaiementProcessorImpl` n'est pas modifié.
- **Au démarrage** : deux beans implémentent `IPaiementProcessor` ; pour tout constructeur qui demande un `IPaiementProcessor`, Spring ne sait pas lequel choisir → `NoUniqueBeanDefinitionException` (« expected single matching bean but found 2 ») et l'application ne démarre pas.
- **Résolution** : `@Primary` sur le décorateur (choix par défaut pour tous les clients, dont la confirmation) et `@Qualifier("paiementProcessorImpl")` sur le paramètre du décorateur pour qu'il reçoive, lui, l'implémentation réelle (sinon il s'injecterait lui-même).
- **Lien SOLID** : OCP (on ajoute un comportement sans modifier une classe validée) et SRP (le chronométrage est séparé du paiement).

## Schéma avant / après (confirmation)

```mermaid
flowchart LR
    subgraph Avant
      LM[LocationManager] --> R1[(findAll)]
      LM --> IF1{if CARTE / VIREMENT / ESPECES}
      LM --> N1[new SmtpClient / new SmsGateway]
    end
    subgraph Après
      C[Confirmation] --> T[ITarificationService] --> P[ICodePromo *]
      C --> D[PaiementProcessorChronometre @Primary] --> I[PaiementProcessorImpl] --> F[ModePaiementFactory] --> S[IModePaiementStrategy *]
      C -- publie --> E((ContratConfirmeEvent))
      E --> L1[NotificationClient] & L2[Comptabilité] & L3[Statistique] & L4[Audit]
    end
```

## Prompts de la phase de découverte

Assistant utilisé : Claude (Claude Code, dans le dépôt `AutoLoc`), avec les PDF des ateliers 5, 6 et 7 joints. Prompt recopié tel quel, fautes comprises.

| Prompt (tel quel) | Ce que nous en avons retenu | Ce que nous avons corrigé ou écarté, et pourquoi |
|---|---|---|
| 1. je vais t'envoyer l atelier 5/6/7 , et vous devez comparer avec mon code , si il y a qlq  chose qui nous manques , ajoute la | Patron retenu pour chaque mission : M1 bean singleton **sans état** (le montant reste en variable locale) ; M2 bean `Clock` injecté (`autoloc.date-simulee` pour simuler le 15 août) + `ModePaiementFactory` alimentée par la `List<IModePaiementStrategy>` que Spring injecte ; M3 **Strategy** (`ICodePromo` : BIENVENUE, ETE10, RENTREE) ; M4 **Observer** (`ContratConfirmeEvent` publié par `ApplicationEventPublisher`, 4 `@EventListener`) ; M5 **Decorator** (`PaiementProcessorChronometre` avec `@Primary` + `@Qualifier("paiementProcessorImpl")`). Vérifié dans les logs : `[PAIEMENT] mode=WALLET montant=380.00 durée=0 ms`, puis audit, comptabilité, statistique, notification. | M1 : `@Scope("request")` est écarté comme correction principale (une instance par requête masque le problème au lieu de le corriger). M4 : on garde `@EventListener` synchrone dans la transaction ; `@TransactionalEventListener(AFTER_COMMIT)` est noté comme amélioration, pas mis en place. M5 : le cas `NoUniqueBeanDefinitionException` est expliqué, mais nous ne l'avons pas reproduit en enlevant `@Primary`. Le statisticien utilise un `AtomicLong`, sinon le compteur aurait exactement le bug de la mission 1. |

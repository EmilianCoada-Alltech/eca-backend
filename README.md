# ECA Backend

Backend du projet **ECA (Espace Collaborateur Alltech)**, une plateforme interne destinée à faciliter la collaboration
entre les collaborateurs Alltech et à centraliser leurs informations professionnelles.

Ce projet constitue le socle technique du futur Espace Collaborateur. Il repose sur une architecture orientée documents,
avec MongoDB comme système de persistance et Spring Boot pour les services backend.

Le projet comprend actuellement :

- Une architecture de données organisée autour de cinq collections MongoDB.
- Des modèles Java et des repositories utilisant Spring Data MongoDB.
- Des objets embarqués pour regrouper les informations directement liées aux collaborateurs.
- Des règles de validation des données.
- Des scripts Liquibase pour initialiser la base de données, insérer les données initiales et créer les index.
- Une API REST couvrant actuellement plusieurs domaines fonctionnels.
- Des tests automatisés couvrant les différentes couches implémentées.

## Technologies utilisées

Le backend ECA s'appuie sur les technologies suivantes :

| Technologie                           | Utilisation                                                 |
|---------------------------------------|-------------------------------------------------------------|
| **Java 21**                           | Langage de développement backend                            |
| **Spring Boot 4.2.0**                 | Framework applicatif                                        |
| **Maven Wrapper**                     | Gestion des dépendances et automatisation de la compilation |
| **MongoDB Community Server 9.0.8**    | Base de données NoSQL                                       |
| **Spring Data MongoDB**               | Accès aux données et persistance des documents              |
| **Liquibase MongoDB Extension 5.0.4** | Initialisation et évolution de la base de données           |
| **JUnit 5**                           | Tests automatisés                                           |
| **Mockito**                           | Simulation des dépendances dans les tests                   |
| **AssertJ**                           | Assertions dans les tests                                   |

### Outils de développement

- **IntelliJ IDEA** — Développement Java.
- **MongoDB Compass** — Consultation et administration de la base MongoDB.
- **Docker Desktop** — Outil disponible pour de futurs besoins de conteneurisation.
- **Git et GitHub** — Gestion du code source et du versionnement.

## Architecture du projet

Le backend ECA adopte une architecture en couches afin de séparer les responsabilités techniques et de faciliter la
maintenance et les évolutions de l'application.

### Principales couches

| Couche       | Responsabilité                                                                      |
|--------------|-------------------------------------------------------------------------------------|
| `config`     | Contient la configuration technique de l'application, notamment celle de Liquibase. |
| `model`      | Définit les modèles métier et les documents persistés dans MongoDB.                 |
| `repository` | Assure l'accès aux collections MongoDB via Spring Data MongoDB.                     |
| `service`    | Accueille la logique métier et les composants applicatifs communs.                  |
| `dto`        | Destiné aux objets de transfert de données échangés avec les clients de l'API.      |
| `mapper`     | Destiné à la conversion entre les modèles de persistance et les DTO.                |
| `controller` | Destiné à l'exposition des fonctionnalités au travers d'endpoints REST.             |

Les couches `model` et `repository` constituent le socle de persistance du projet. Les couches `controller`, `dto`,
`mapper` et `service` sont également utilisées pour exposer les fonctionnalités de l'API REST et organiser la
logique applicative.

### Organisation des packages

Le projet utilise `fr.alltech.eca` comme package racine. Les classes sont regroupées par responsabilité technique et
par domaine fonctionnel.

L'organisation actuelle du code source est la suivante :

```text
fr.alltech.eca
|
+---config
|
+---controller
|   +---agency
|   +---collaborator
|   \---tool
|
+---dto
|   +---agency
|   +---collaborator
|   |   +---directory
|   |   +---profile
|   |   \---tool
|   \---tool
|
+---exception
|
+---mapper
|   +---agency
|   +---collaborator
|   \---tool
|
+---model
|   +---agency
|   +---audit
|   +---collaborator
|   +---notification
|   \---tool
|
+---repository
|   +---agency
|   +---audit
|   +---collaborator
|   +---notification
|   \---tool
|
\---service
    +---agency
    +---collaborator
    +---common
    \---tool
```

#### Principaux domaines métier

- `agency` — Gestion des agences, de leurs adresses et de leurs coordonnées géographiques.
- `audit` — Modèle et accès aux journaux d'audit.
- `collaborator` — Profils collaborateurs et données embarquées associées, notamment les tags, les outils personnels et
  les préférences d'affichage.
- `notification` — Gestion des notifications.
- `tool` — Catalogue des outils officiels.

#### Organisation des couches

- `controller` — Expose les fonctionnalités au travers des endpoints REST.
- `dto` — Définit les objets de transfert utilisés pour les requêtes et les réponses de l'API.
- `mapper` — Assure la conversion entre les modèles métier et les DTO.
- `model` — Définit les documents MongoDB et les objets métier associés.
- `repository` — Fournit les interfaces d'accès aux collections MongoDB via Spring Data MongoDB.
- `service` — Regroupe la logique applicative et métier.
- `config` — Contient la configuration technique, notamment celle de Liquibase.
- `exception` — Regroupe les exceptions métier et leur traitement global.
- `service.common` — Contient les composants techniques communs, notamment `SequenceDefinitions` et `SequenceGenerator`.

### Flux de traitement des requêtes

L'architecture de l'API REST suit le circuit général suivant :

```text
Client HTTP
    |
    v
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
MongoDB
```

Les opérations de conversion entre les objets échangés par l'API et les modèles métier sont assurées par les mappers :

```text
DTO <----> Mapper <----> Model
```

Chaque couche possède un rôle distinct :

1. **Controller :** reçoit les requêtes HTTP, délègue leur traitement et prépare les réponses.
2. **Service :** applique les règles métier et coordonne les opérations applicatives.
3. **Mapper :** convertit les objets de transfert (DTO) en modèles métier et inversement lorsque nécessaire.
4. **Repository :** effectue les opérations de lecture et d'écriture dans MongoDB.
5. **Model :** représente les documents et les objets métier utilisés par l'application.
6. **MongoDB :** stocke les documents et fournit les données demandées.

Les réponses suivent le chemin inverse, avec conversion des modèles en DTO lorsque nécessaire.

Cette séparation permet notamment de ne pas disperser la logique métier dans les contrôleurs ou les repositories.

Ce flux décrit le fonctionnement général des fonctionnalités API actuellement implémentées. Il ne préjuge pas de
l'intégration future de mécanismes tels que l'authentification ou la gestion des accès.

### Organisation des tests

Les tests sont regroupés dans `src/test/java/fr/alltech/eca`, selon une organisation qui reprend celle du code source
principal.

Ils couvrent actuellement les composants suivants :

- **Tests des modèles :** vérification du comportement des modèles métier, des constructeurs, des accesseurs et des
  règles de validation.
- **Tests des repositories :** vérification des opérations de persistance et d'accès aux données MongoDB.
- **Tests des services :** vérification de la logique applicative et des règles métier.
- **Tests des mappers :** vérification de la conversion entre les modèles métier et les objets de transfert (DTO).
- **Tests des contrôleurs :** vérification du traitement des requêtes et des réponses de l'API REST.
- **Tests de l'application :** vérification du contexte de démarrage de l'application Spring Boot.

La suite de tests automatisés comprend actuellement 175 tests.

## Structure de la base de données

Le backend ECA utilise **MongoDB** comme système de gestion de base de données.

La nouvelle architecture repose sur cinq collections applicatives. Elle privilégie une modélisation orientée documents,
avec le collaborateur comme entité centrale et des objets embarqués lorsque les données appartiennent directement à son
profil.

### Collections

| Collection      | Modèle         | Description                                                  |
|-----------------|----------------|--------------------------------------------------------------|
| `collaborators` | `Collaborator` | Profils et informations professionnelles des collaborateurs. |
| `agencies`      | `Agency`       | Informations relatives aux agences Alltech.                  |
| `tools`         | `Tool`         | Catalogue des outils internes officiels.                     |
| `notifications` | `Notification` | Notifications destinées aux collaborateurs.                  |
| `audit_logs`    | `AuditLog`     | Journaux des modifications et informations de traçabilité.   |

### Collaborateurs

La collection `collaborators` constitue le cœur de la base de données.

Chaque document représente un collaborateur et contient notamment :

- Son identifiant AD, utilisé comme identifiant MongoDB (`_id`).
- Son prénom, son nom et son adresse e-mail.
- Son code agence (`agencyCode`).
- Sa présentation et l'URL de sa photo.
- L'état d'avancement de son onboarding.
- Ses tags professionnels.
- Ses préférences concernant les outils officiels.
- Ses outils personnels.

Les informations directement liées au profil sont regroupées dans le document collaborateur lorsque cela est pertinent.

Les collaborateurs sont destinés à être visibles dans l'annuaire dès la création de leur compte, indépendamment de
l'état de leur onboarding.

### Tags

Les informations professionnelles sont représentées par une liste de tags embarqués dans le document collaborateur.

Chaque tag contient deux propriétés :

- `type` — Catégorie du tag.
- `value` — Valeur associée.

Les types actuellement utilisés dans les données de développement comprennent notamment :

- `profession`
- `competence`
- `client`
- `mission`
- `expertise`
- `solicitable`

Les types et les valeurs sont représentés par des chaînes de caractères. La nomenclature définitive reste susceptible
d'évoluer selon les besoins fonctionnels.

### Agences

Les agences disposent de leur propre collection.

Chaque agence possède notamment :

- Un identifiant significatif correspondant à son code.
- Un nom.
- Une adresse embarquée.
- Une localisation géographique facultative, représentée par une latitude et une longitude.

Le collaborateur conserve son `agencyCode`, qui permet de retrouver l'agence correspondante.

### Outils

Deux catégories d'informations relatives aux outils sont distinguées.

#### Catalogue officiel

La collection `tools` contient les informations des outils internes gérés par Alltech :

- `id` — Identifiant de l'outil.
- `name` — Nom de l'outil.
- `description` — Description facultative.
- `url` — Adresse de l'outil.

#### Préférences et outils personnels

Les préférences concernant les outils officiels sont stockées dans le document collaborateur sous la forme d'une liste
`toolPreferences`.

Chaque préférence contient :

- `toolId` — Identifiant de l'outil officiel.
- `visible` — Indique si l'outil doit être affiché.
- `position` — Position d'affichage.

Les collaborateurs peuvent également déclarer leurs propres outils dans `personalTools`. Ces objets embarqués
contiennent :

- `name` — Nom de l'outil.
- `description` — Description facultative.
- `url` — Adresse de l'outil.
- `visible` — Indique si l'outil doit être affiché.
- `position` — Position d'affichage.

Les informations du catalogue officiel ne sont pas dupliquées dans les préférences individuelles. Les préférences
du collaborateur ne stockent que les références aux outils officiels et leurs paramètres d'affichage.

Lors de la consultation des outils d'un collaborateur, le backend combine les outils du catalogue officiel avec ses
préférences individuelles et ses outils personnels :

- Chaque outil officiel est associé à la préférence correspondante du collaborateur, lorsqu'elle existe.
- Les paramètres `visible` et `position` déterminent son affichage.
- Les outils personnels sont ajoutés à cette liste avec leurs propres paramètres d'affichage.
- L'ensemble est présenté comme une liste unifiée, sans dupliquer les données du catalogue officiel dans le document
  collaborateur.

### Notifications

Les notifications sont stockées dans une collection indépendante.

Chaque notification est associée à un collaborateur et contient notamment :

- Son identifiant.
- L'identifiant du collaborateur destinataire (`collaboratorId`).
- Son type.
- Son message.
- Son état de lecture (`read`).
- Sa date de création (`createdAt`).

### *Journalisation des modifications*

La collection `audit_logs` est prévue pour accueillir les événements de traçabilité de l'application.

Le modèle `AuditLog` permet de représenter les informations associées à une modification, notamment :

- Le type et l'identifiant de l'entité concernée.
- Le type d'action effectué.
- L'identifiant de l'auteur de l'action.
- La date de l'événement.
- Les informations relatives aux champs concernés et à leurs modifications, lorsque nécessaire.

Le périmètre fonctionnel de la journalisation reste à définir, notamment concernant les modifications administratives et
les actions effectuées directement par les collaborateurs.

La présence de cette collection et de son modèle ne signifie pas que toutes les opérations de l'API génèrent
actuellement des événements d'audit.

### Identifiants et relations

Les identifiants des documents indépendants sont représentés par des chaînes de caractères (`String`) dans les modèles
Java.

L'identifiant du collaborateur correspond à son identifiant Active Directory et est utilisé comme `_id` dans MongoDB.

Les références entre documents sont représentées par des identifiants ou des codes significatifs stockés dans les
attributs concernés.

Par exemple :

- `agencyCode` permet de retrouver l'agence d'un collaborateur.
- `toolId` permet de retrouver un outil officiel depuis une préférence individuelle.
- `collaboratorId` permet d'associer une notification à son destinataire.

Ces références sont **logiques** : MongoDB ne garantit pas automatiquement l'existence des documents référencés. Leur
cohérence doit être assurée par la logique applicative.

### Documents embarqués

Plusieurs objets sont intégrés directement dans les documents qui les contiennent :

- `AgencyAddress` et `GeoLocation` dans `Agency`.
- `Tag`, `ToolPreference` et `PersonalTool` dans `Collaborator`.

Ces objets ne possèdent pas de collection indépendante. Leur cycle de vie dépend du document qui les contient.

### Conventions de modélisation

La conception actuelle repose sur les conventions suivantes :

- Les noms techniques des modèles, attributs et collections sont en anglais.
- Les documents indépendants disposent de leur propre collection.
- Les informations étroitement liées à un collaborateur sont embarquées dans son document.
- Les références entre documents utilisent des identifiants ou codes significatifs.
- La cohérence des références entre collections est assurée par la logique applicative.
- Les validations des objets embarqués sont propagées depuis leurs documents parents lorsque nécessaire.

Cette architecture privilégie les documents autonomes et limite les collections d'association et les référentiels
indépendants lorsque leur séparation n'apporte pas de bénéfice fonctionnel identifié.

## Initialisation de la base de données

L'initialisation et l'évolution de la base de données sont gérées par **Liquibase**, à l'aide de l'extension MongoDB
`liquibase-mongodb`.

Les changements sont définis dans des fichiers XML appelés *changelogs*. Ils permettent de versionner les opérations de
création des collections, de création des index et d'insertion des données initiales.

### Organisation des fichiers

Les changelogs sont regroupés dans `src/main/resources/db/changelog/` :

```text
db/changelog/
|
+---db.changelog-master.xml
|
+---db.changelog-structure.xml
|
+---db.changelog-seed.xml
|
+---changes
|   +---001-create-collections.xml
|   \---002-create-indexes.xml
|
\---data
    +---seed.xml
    +---001-insert-agencies.xml
    +---002-insert-tools.xml
    +---003-insert-collaborators.xml
    \---004-insert-notifications.xml
```

Le fichier `db.changelog-master.xml` constitue le point d'entrée de Liquibase. Il référence les changelogs de structure
et de données initiales.

Le fichier `db.changelog-structure.xml` regroupe les opérations de création des collections et des index.

Le fichier `db.changelog-seed.xml` référence `data/seed.xml`, qui regroupe les fichiers d'insertion des données
initiales.

### Organisation des changesets

Les changements sont organisés selon les catégories suivantes :

| Plage     | Type      | Contenu                                              |
|-----------|-----------|------------------------------------------------------|
| `001–005` | Structure | Création des cinq collections applicatives.          |
| `006–013` | Index     | Création des huit index.                             |
| `014–017` | Données   | Insertion des données initiales et de démonstration. |

Les données initiales comprennent :

- Les agences Alltech.
- Le catalogue des outils officiels.
- Les profils collaborateurs de démonstration.
- Une notification de démonstration.

Les données de démonstration sont fictives et ne représentent pas nécessairement des collaborateurs ou des clients réels
d'Alltech.

La collection `audit_logs` est initialisée sans entrée artificielle.

### Index MongoDB

Les index sont définis pour soutenir les principales recherches et opérations de consultation.

Ils concernent notamment :

- Les recherches de collaborateurs par prénom et nom.
- Le filtrage des collaborateurs par agence.
- Le filtrage par type et valeur de tag.
- La consultation des notifications par collaborateur, état de lecture et date de création.
- La consultation des journaux d'audit par entité, date et auteur.

Les index pourront être ajustés en fonction de l'évolution des requêtes de l'API et de l'évaluation de leurs
performances.

### Configuration et activation

L'exécution de Liquibase est contrôlée par la propriété :

`eca.liquibase.enabled`

La connexion à MongoDB est configurée à l'aide de :

`spring.mongodb.uri`

La configuration Java personnalisée est située dans `LiquibaseConfiguration`.

Cette configuration contrôle l'exécution du changelog principal en fonction de l'activation de Liquibase.

L'URI MongoDB détermine la base de données cible. Il est donc important de vérifier la configuration utilisée avant
toute opération d'initialisation ou de réinitialisation.

### Suivi des migrations

Liquibase conserve l'historique des changements exécutés dans deux collections MongoDB :

- `DATABASECHANGELOG` — Historique des changesets appliqués.
- `DATABASECHANGELOGLOCK` — Gestion du verrouillage pendant l'exécution des migrations.

Ce mécanisme permet de suivre les migrations et d'éviter de réexécuter les changesets déjà appliqués.

Les évolutions de la structure de la base doivent être réalisées en ajoutant de nouveaux changements Liquibase plutôt
qu'en modifiant arbitrairement les changements déjà exécutés.

## Installation et configuration locale

### Prérequis

Avant de lancer le backend, les outils suivants doivent être disponibles :

- **Java 21**
- **MongoDB Community Server 9.0.8**
- **Git**

Le projet utilise Maven Wrapper (`mvnw`), il n'est donc pas nécessaire d'installer Maven globalement.

Les outils suivants sont également utilisés pendant le développement :

- IntelliJ IDEA.
- MongoDB Compass.
- Docker Desktop.

### Récupération du projet

Depuis un terminal :

```powershell
git clone <repository-url>
cd eca-backend
```

### Configuration MongoDB

Le développement repose sur une instance MongoDB locale accessible avec les paramètres suivants :

| Paramètre                                 | Valeur               |
|-------------------------------------------|----------------------|
| Hôte                                      | `localhost`          |
| Port                                      | `27017`              |
| Base principale                           | `eca`                |
| Base de développement et d'initialisation | `eca_test`           |
| Base des tests automatisés                | `eca_automated_test` |

Ces bases permettent de séparer les données de l'application, les opérations d'initialisation manuelle et les tests
automatisés.

**Attention :** les scripts de réinitialisation sont destinés à la base `eca_test`. Ne les exécutez pas contre la base
principale `eca`.

### Configuration Spring Boot

La connexion MongoDB et l'activation de Liquibase sont contrôlées par les propriétés suivantes :

| Propriété               | Rôle                                                           |
|-------------------------|----------------------------------------------------------------|
| `spring.mongodb.uri`    | Définit l'URI de connexion et la base de données cible.        |
| `eca.liquibase.enabled` | Active ou désactive l'initialisation de la base par Liquibase. |

La configuration doit être adaptée à l'environnement d'exécution.

Avant de lancer l'application ou les scripts d'initialisation, vérifiez toujours la base MongoDB ciblée et l'état
d'activation de Liquibase.

### Initialisation de la base de développement

Les scripts PowerShell d'administration de la base se trouvent dans le répertoire `scripts/db/` :

| Script                    | Fonction                                                            |
|---------------------------|---------------------------------------------------------------------|
| `db-init.ps1`             | Initialise la base de données.                                      |
| `db-seed.ps1`             | Exécute les opérations d'insertion des données initiales.           |
| `db-reset.ps1`            | Réinitialise la base de développement après confirmation explicite. |
| `db-status.ps1`           | Vérifie la connexion, les collections et l'état des changelogs.     |
| `Invoke-EcaLiquibase.ps1` | Centralise l'exécution de Liquibase.                                |

Pour vérifier l'état de la base :

```powershell
.\scripts\db\db-status.ps1
```

Pour initialiser la base :

```powershell
.\scripts\db\db-init.ps1
```

Pour exécuter les opérations de seed :

```powershell
.\scripts\db\db-seed.ps1
```

La réinitialisation de la base `eca_test` est une opération destructive. Le script demande une confirmation explicite
avant de poursuivre.

### Lancer l'application

Depuis la racine du projet :

```powershell
.\mvnw.cmd spring-boot:run
```

### Compiler le projet

```powershell
.\mvnw.cmd clean compile
```

## API REST

Le backend ECA expose une API REST organisée autour des principaux domaines fonctionnels de l'application.

Les fonctionnalités actuellement implémentées couvrent :

- **Collaborateurs** — Consultation de l'annuaire, consultation des profils, modification de son propre profil et
  gestion des informations personnelles.
- **Agences** — Consultation des informations relatives aux agences Alltech.
- **Outils** — Consultation du catalogue officiel des outils internes.

L'API Collaborateur permet notamment :

- De consulter son propre profil.
- De consulter le profil public d'un collaborateur.
- De rechercher des collaborateurs.
- De modifier les informations de son propre profil.
- D'ajouter, modifier et supprimer ses outils personnels.
- De gérer ses préférences d'affichage des outils officiels.

La réponse relative aux outils d'un collaborateur combine le catalogue officiel, ses préférences individuelles et ses
outils personnels.

Les contrats détaillés des endpoints, leurs paramètres, les DTO associés et les statuts HTTP sont documentés dans le
document **API Reference**, qui constitue la référence pour suivre les évolutions de l'API.

### Architecture

L'API repose sur une architecture en couches :

- Des **DTO** pour définir les données reçues et retournées par les endpoints.
- Des **mappers** pour convertir les modèles de persistance et les DTO.
- Des **services** pour centraliser la logique applicative.
- Des **controllers** pour exposer les endpoints REST.

Les modèles MongoDB ne sont pas directement exposés aux applications clientes. Les échanges passent par les DTO et les
conversions réalisées par les mappers.

### Authentification et gestion des accès

L'intégration avec Active Directory et Keycloak n'est pas encore implémentée dans le backend.

Les contrôleurs actuels ne constituent donc pas encore une couche d'accès sécurisée intégrée aux mécanismes
d'authentification et d'autorisation d'Alltech.

L'intégration avec ces mécanismes devra être réalisée ultérieurement, en coordination avec les interlocuteurs concernés.

### Évolutions et périmètre actuel

L'API constitue une première implémentation des fonctionnalités backend nécessaires à l'Espace Collaborateur.

Les domaines des notifications et de la journalisation disposent de modèles et de repositories, mais ne disposent pas
encore d'une API métier complète.

Les évolutions restantes concernent notamment l'intégration de l'authentification, la définition des règles
d'autorisation et les vérifications d'intégration HTTP.

Les huit endpoints Collaborators ont été vérifiés manuellement à l'aide de Postman. Les échanges JSON, la
désérialisation des requêtes et le comportement des mises à jour partielles, y compris la gestion des valeurs `null`
explicites, ont également été vérifiés.

Ces vérifications manuelles complètent les tests automatisés, sans remplacer d'éventuels futurs tests d'intégration HTTP
automatisés.

## Tests automatisés

Le projet dispose d'une suite de tests automatisés couvrant les principales couches de l'application.

### Technologies utilisées

- **JUnit 5** — Exécution des tests.
- **Mockito** — Simulation des dépendances lorsque nécessaire.
- **AssertJ** — Vérification des résultats.
- **Spring Boot Test** — Tests intégrés à l'environnement Spring.

### Couverture actuelle

Les tests couvrent notamment :

- La création et la validation des modèles et de leurs objets embarqués.
- Les valeurs par défaut et les contraintes de validation.
- Les opérations de persistance et les recherches des repositories.
- La logique applicative des services.
- La conversion entre modèles et DTO par les mappers.
- Le comportement des endpoints des controllers.
- Le chargement du contexte de l'application.

La suite de tests couvre les domaines Collaborator, Agency, Tool, Notification et AuditLog, ainsi que les composants
associés.

Le projet compte actuellement **175 tests automatisés**.

### Exécution des tests

Depuis la racine du projet, exécuter :

```powershell
.\mvnw.cmd clean test
```

Pour compiler le projet sans exécuter les tests :

```powershell
.\mvnw.cmd clean compile
```

### Isolation des données de test

Les tests automatisés doivent utiliser une base MongoDB dédiée afin de ne pas modifier les données de développement ou
de production.

La base `eca_automated_test` est réservée à cet usage. La base `eca` ne doit jamais être utilisée pour les tests
automatisés.

Les tests doivent rester indépendants et reproductibles : leur exécution ne doit pas dépendre de données laissées par
une exécution précédente.

La suite de tests automatisés comprend actuellement **175 tests**, tous validés lors de la dernière vérification du
projet.

Les endpoints Collaborators ont également fait l'objet de vérifications manuelles avec Postman, notamment pour contrôler
les réponses HTTP, la désérialisation JSON et le comportement des mises à jour partielles.

La couverture automatisée pourra être complétée ultérieurement par des tests d'intégration HTTP plus approfondis,
notamment pour la gestion des erreurs HTTP et l'intégration de l'authentification.

## Périmètre actuel et évolutions

### État actuel du projet

La refonte du backend ECA a permis de mettre en place un socle technique organisé autour de cinq collections MongoDB :

- `collaborators` — Profils des collaborateurs et informations associées.
- `agencies` — Informations relatives aux agences Alltech.
- `tools` — Catalogue officiel des outils internes.
- `notifications` — Notifications destinées aux collaborateurs.
- `audit_logs` — Structure prévue pour la journalisation des modifications.

Le socle technique comprend actuellement :

- Les modèles Java et leurs objets embarqués.
- Les repositories Spring Data MongoDB.
- Les règles de validation des données.
- Les scripts Liquibase pour créer les collections et les index, et insérer les données initiales.
- Des données de référence et de démonstration.
- Des scripts PowerShell pour initialiser, alimenter, réinitialiser et vérifier la base de développement.
- Une API REST couvrant les domaines des collaborateurs, des agences et des outils.
- Des DTO, mappers, services et controllers organisés par domaine fonctionnel.
- Des tests automatisés couvrant les principales couches de l'application.

Cette refonte privilégie une architecture orientée documents : les informations propres à un collaborateur sont
regroupées dans son document lorsque cela est pertinent, tandis que les données partagées disposent de collections
indépendantes.

### Fonctionnalités et évolutions restantes

Les prochaines étapes concernent principalement :

- L'intégration de l'authentification et des autorisations avec les mécanismes externes d'Alltech.
- La définition et la mise en œuvre des règles d'accès aux fonctionnalités de l'API.
- La définition du périmètre fonctionnel de la journalisation et l'intégration éventuelle des événements d'audit.
- La conception et l'implémentation de l'API de gestion des notifications.
- La validation des règles métier restant à confirmer avec Alltech.
- Le complément éventuel de la couverture automatisée par des tests d'intégration HTTP.

Les vérifications manuelles des endpoints Collaborators avec Postman ont déjà été réalisées.

Les fonctionnalités frontend et le déploiement en production seront traités dans les phases ultérieures du projet.

### Points restant à confirmer

Certains choix fonctionnels nécessitent encore une validation auprès des interlocuteurs Alltech :

- La nomenclature définitive des types de tags et les règles associées.
- Les modalités de synchronisation des informations collaborateurs depuis Active Directory.
- Les règles d'attribution et de gestion des accès via les mécanismes externes à ECA.
- Les règles de gestion du catalogue officiel des outils.
- Les événements devant être journalisés et les informations à conserver dans les journaux d'audit.
- Les règles de création, de lecture et de traitement des notifications.
- Les règles de gestion des références entre les documents MongoDB.

La modélisation et les règles métier pourront évoluer en fonction des réponses apportées et des besoins fonctionnels
confirmés.

### Documentation complémentaire

La documentation du projet est organisée dans le répertoire `docs/`.

Elle comprend notamment :

- [Documentation de modélisation de la base de données](docs/architecture/modelisation-bdd.md) — Description des
  collections, modèles, attributs et relations.
- [Documentation de la refonte de l'architecture](docs/architecture/architecture-bdd.md) — Présentation des choix de
  conception et de l'architecture actuelle.
- [Initialisation de la base de données](docs/implementation/initialisation-bdd.md) — Fonctionnement de Liquibase et
  initialisation MongoDB.
- [Documentation des scripts de base de données](docs/implementation/scripts-bdd.md) — Utilisation des scripts
  PowerShell.
- [Référence de l'API REST](docs/api/reference-api.md) — Documentation détaillée des endpoints, DTO, paramètres,
  réponses et règles métier.
- [Architecture technique initiale (archive)](docs/archive/architecture-technique.md) — Documentation historique de la
  première architecture du projet.

Ces documents sont maintenus à jour au fur et à mesure de l'évolution du backend. La référence API constitue notamment
la source de vérité pour les contrats et comportements des endpoints.
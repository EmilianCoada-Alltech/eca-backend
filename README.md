# ECA Backend

Backend du projet **ECA (Espace Collaborateur Alltech)**, une plateforme interne destinée à faciliter la collaboration
entre les collaborateurs Alltech et à centraliser leurs informations professionnelles.

Ce projet constitue le socle technique du futur Espace Collaborateur. Il se concentre actuellement sur la modélisation
des données, leur persistance dans MongoDB et la mise en place des fondations techniques du backend.

Le projet comprend actuellement :

- Une architecture de données organisée autour de cinq collections MongoDB.
- Des modèles Java et des repositories utilisant Spring Data MongoDB.
- Des objets embarqués pour regrouper les informations directement liées aux collaborateurs.
- Des règles de validation des données.
- Des scripts Liquibase pour initialiser la base de données, insérer les données initiales et créer les index.
- Des tests automatisés couvrant les modèles et les opérations de persistance.

L'API REST métier reste à développer. L'ancienne implémentation du référentiel des professions a été retirée dans le
cadre de la simplification de l'architecture.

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

Les couches `model` et `repository` constituent actuellement le socle de persistance du projet. Les couches `dto`,
`mapper` et `controller` sont préparées dans la structure du projet, mais restent à développer dans le cadre de la
future API REST.

### Organisation des packages

Le projet utilise `fr.alltech.eca` comme package racine. Les classes sont regroupées selon leur responsabilité et leur
domaine fonctionnel.

L'organisation actuelle est la suivante :

```text
fr.alltech.eca
|
+---config
|
+---controller
|
+---dto
|
+---mapper
|
+---model
|   +---agency
|   +---audit
|   +---collaborator
|   +---notification
|   +---tool
|
+---repository
|   +---audit
|   +---collaborator
|   +---notification
|
\---service
    \---common
```

Les principaux domaines métier sont organisés comme suit :

- `model.agency` — Agences, adresses et coordonnées géographiques.
- `model.audit` — Journaux d'audit.
- `model.collaborator` — Profils collaborateurs et objets embarqués associés.
- `model.notification` — Notifications.
- `model.tool` — Catalogue des outils internes.

Les repositories sont regroupés par domaine fonctionnel. Les repositories des agences et des outils sont directement
placés dans `repository`, tandis que ceux des collaborateurs, notifications et journaux d'audit disposent de
sous-packages dédiés.

Le package `service.common` contient les composants techniques communs, notamment `SequenceDefinitions` et
`SequenceGenerator`.

### Flux de traitement des requêtes

L'architecture cible suit le circuit suivant :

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
Mapper / Model
    |
    v
Repository
    |
    v
MongoDB
```

Chaque couche possède un rôle distinct :

1. **Controller :** reçoit les requêtes HTTP et prépare les réponses.
2. **Service :** applique les règles métier et coordonne les opérations applicatives.
3. **Mapper :** convertit les objets de persistance en DTO et inversement lorsque nécessaire.
4. **Repository :** effectue les opérations de lecture et d'écriture dans MongoDB.
5. **MongoDB :** stocke les documents et fournit les données demandées.

Les réponses suivent le chemin inverse.

Cette séparation permet notamment de ne pas disperser la logique métier dans les contrôleurs ou les repositories.

Ce flux décrit l'architecture cible de l'API ; toutes ces couches ne sont pas encore implémentées.

### Organisation des tests

Les tests sont regroupés dans `src/test/java/fr/alltech/eca`.

Ils couvrent actuellement principalement :

- **Tests des modèles :** vérification du comportement des modèles, des constructeurs, des accesseurs et des règles de
  validation.
- **Tests des repositories :** vérification de la persistance, de la récupération et de la suppression des documents
  dans MongoDB.

Les tests des services et des contrôleurs seront ajoutés au fur et à mesure de l'implémentation de l'API.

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

Les informations du catalogue officiel ne sont pas dupliquées dans les préférences individuelles.

### Notifications

Les notifications sont stockées dans une collection indépendante.

Chaque notification est associée à un collaborateur et contient notamment :

- Son identifiant.
- L'identifiant du collaborateur destinataire (`collaboratorId`).
- Son type.
- Son message.
- Son état de lecture (`read`).
- Sa date de création (`createdAt`).

### Journalisation des modifications

La collection `audit_logs` est destinée à conserver les informations relatives aux modifications effectuées sur les
données de l'application.

Un journal peut notamment contenir :

- Le type et l'identifiant de l'entité concernée.
- Le nom du champ modifié.
- L'ancienne et la nouvelle valeur.
- L'identifiant de l'auteur de la modification.
- La date de modification.
- Le type d'action effectué.

Les modalités définitives de journalisation restent à préciser.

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
    +---014-insert-agencies.xml
    +---015-insert-tools.xml
    +---016-insert-collaborators.xml
    \---017-insert-notifications.xml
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

Les index pourront être ajustés lorsque les requêtes réelles de l'API seront définies et que leurs performances auront
été évaluées.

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

L'API REST métier du backend ECA reste à développer.

L'ancienne implémentation du référentiel des professions a été retirée dans le cadre de la refonte de l'architecture et
de la simplification du modèle de données.

La future API devrait couvrir les principaux domaines fonctionnels suivants,
sous réserve de validation des besoins et des règles métier :

- **Collaborateurs** — Consultation de l'annuaire et des profils collaborateurs.
- **Agences** — Consultation des informations relatives aux agences Alltech.
- **Outils** — Consultation du catalogue officiel des outils internes.
- **Notifications** — Consultation et gestion de l'état de lecture des notifications.
- **Journalisation** — Traçabilité des modifications selon les règles qui seront définies.

### Architecture cible

L'API suivra une architecture en couches reposant sur :

- Des **DTO** pour définir les données reçues et retournées par les endpoints.
- Des **mappers** pour convertir les modèles de persistance et les DTO.
- Des **services** pour centraliser la logique métier.
- Des **controllers** pour exposer les endpoints REST.

Les modèles MongoDB ne seront pas directement exposés aux applications clientes.

### Authentification et gestion des accès

L'intégration avec Active Directory et Keycloak n'est pas incluse dans le périmètre actuel du développement backend.

L'architecture de l'API devra néanmoins permettre une intégration ultérieure avec les mécanismes d'authentification et
de gestion des autorisations mis en place par Alltech.

Les règles d'accès aux différentes fonctionnalités restent à définir avec les interlocuteurs concernés.

### Évolution de l'API

Les endpoints et leurs contrats seront définis progressivement à partir des besoins fonctionnels confirmés et du nouveau
modèle de données.

## Tests automatisés

Le projet dispose de tests automatisés couvrant les modèles MongoDB et la couche repository.

### Technologies utilisées

- **JUnit 5** — Exécution des tests.
- **Mockito** — Simulation des dépendances lorsque nécessaire.
- **AssertJ** — Vérification des résultats.
- **Spring Boot Test** — Tests intégrés à l'environnement Spring.
- **Spring Boot Test** — Tests du contexte Spring et de la couche de persistance MongoDB.

### Couverture actuelle

Les tests couvrent notamment :

- La création et la validation des modèles.
- Les valeurs par défaut et les contraintes de validation.
- Les opérations de persistance des repositories.
- Les recherches et critères de requête définis dans les repositories.

Les tests portent sur les modèles et repositories actuellement présents dans le projet : Collaborator, Agency, Tool,
Notification et AuditLog, ainsi que leurs objets embarqués.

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

## Périmètre actuel et évolutions

### État actuel du projet

La refonte du backend ECA a permis de mettre en place un socle technique simplifié, organisé autour de cinq collections
MongoDB :

- `collaborators` — Profils des collaborateurs et informations associées.
- `agencies` — Informations relatives aux agences Alltech.
- `tools` — Catalogue officiel des outils internes.
- `notifications` — Notifications destinées aux collaborateurs.
- `audit_logs` — Journalisation des modifications.

Le socle technique comprend actuellement :

- Les modèles Java et leurs objets embarqués.
- Les repositories Spring Data MongoDB.
- Les règles de validation des données.
- Les scripts Liquibase pour créer les collections et les index, et insérer les données initiales.
- Des données de référence et de démonstration.
- Des scripts PowerShell pour initialiser, alimenter, réinitialiser et vérifier la base de développement.
- Des tests automatisés couvrant les modèles et les repositories.

Cette refonte privilégie une architecture orientée documents : les informations propres à un collaborateur sont
regroupées dans son document lorsque cela est pertinent, tandis que les données partagées disposent de collections
indépendantes.

### Fonctionnalités restant à développer

Les prochaines étapes du développement comprennent notamment :

- La conception et l'implémentation de l'API REST métier.
- La définition des DTO, mappers, services et controllers.
- La mise en place des opérations de consultation et de mise à jour des profils collaborateurs.
- La consultation des agences et du catalogue officiel des outils.
- La gestion des notifications.
- La définition des règles fonctionnelles de journalisation et l'intégration de l'audit.
- La documentation des contrats et comportements de l'API.

Les fonctionnalités frontend, l'intégration avec les systèmes externes et le déploiement en production seront traités
dans les phases ultérieures du projet.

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

Elle couvre notamment :

- La conception du modèle de données MongoDB.
- L'initialisation de la base et le fonctionnement de Liquibase.
- Les scripts PowerShell de gestion de la base de données.
- L'architecture technique et les choix d'implémentation.

Les documents seront maintenus à jour au fur et à mesure de l'évolution du backend.


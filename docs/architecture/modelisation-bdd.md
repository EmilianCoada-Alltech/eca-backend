# Conception de la base de données — ECA

**Projet :** ECA — Espace Collaborateur Alltech  
**Document :** Conception de la base de données  
**Version :** 2.0 — Document de travail  
**Date :** 1 décembre 2026  
**Statut :** Architecture cible simplifiée — en cours de validation

## 1. Objectif et périmètre de la conception

### 1.1 Objectif

Ce document décrit la conception de la base de données MongoDB du projet ECA (Espace Collaborateur Alltech).

Il constitue la référence technique pour la structure des données utilisées par le backend. Il présente notamment :

- Les collections MongoDB et leur rôle.
- Les modèles Java associés.
- Les attributs et leurs types.
- Les objets embarqués dans les documents.
- Les références logiques entre collections.
- Les règles de validation des données.
- Les conventions de modélisation retenues.

Il complète `refonte-bdd.md`, qui présente le contexte, les motivations et les décisions ayant conduit à la
simplification du modèle initial.

### 1.2 Périmètre fonctionnel des données

La nouvelle architecture repose sur cinq collections MongoDB :

| Collection      | Modèle         | Rôle                                                     |
|-----------------|----------------|----------------------------------------------------------|
| `collaborators` | `Collaborator` | Profils et informations propres aux collaborateurs       |
| `agencies`      | `Agency`       | Informations relatives aux agences Alltech               |
| `tools`         | `Tool`         | Catalogue officiel des outils internes                   |
| `notifications` | `Notification` | Notifications individuelles destinées aux collaborateurs |
| `audit_logs`    | `AuditLog`     | Traçabilité des modifications                            |

Le document `Collaborator` constitue le modèle central. Il regroupe les informations du collaborateur ainsi que
plusieurs objets embarqués :

- `Tag` : profession, compétence, client, mission ou autre information qualifiante.
- `ToolPreference` : préférences d'affichage des outils officiels.
- `PersonalTool` : outils personnels ajoutés par le collaborateur.

Les collections indépendantes sont conservées lorsque les données sont partagées, gérées séparément ou nécessitent leur
propre cycle de vie.

### 1.3 Principes de conception

La modélisation repose sur les principes suivants :

- **Approche orientée documents :** organiser les données en fonction de leur utilisation dans l'application.
- **Centralisation des profils :** regrouper les informations propres à un collaborateur dans un document largement
  autonome.
- **Objets embarqués :** privilégier l'intégration des données directement liées au profil lorsqu'elles n'ont pas besoin
  d'une collection indépendante.
- **Collections indépendantes :** conserver séparément les données partagées ou gérées centralement.
- **Références logiques :** utiliser des identifiants pour relier les documents indépendants, avec une vérification de
  cohérence assurée par l'application.
- **Évolutivité :** conserver une structure suffisamment simple pour permettre l'ajout de fonctionnalités sans
  complexifier prématurément le modèle.

### 1.4 Limites du périmètre

Ce document porte sur la structure et la validation des données persistées dans MongoDB.

Il ne définit pas en détail :

- Les règles fonctionnelles complètes de l'application.
- Les contrats des endpoints de l'API REST.
- Les mécanismes d'authentification et de gestion des habilitations.
- La synchronisation avec Active Directory.
- Les mécanismes automatiques de génération des notifications.
- Le fonctionnement complet de la journalisation et de l'audit.

Ces éléments pourront être précisés dans les documents techniques et fonctionnels correspondants.

### 1.5 Statut de la conception

Cette conception décrit l'architecture cible simplifiée retenue à la suite des échanges de conception avec Alltech.

Les modèles, attributs et règles présentés dans ce document doivent rester cohérents avec l'implémentation réelle du
backend et les scripts d'initialisation Liquibase.

Les règles métier qui ne sont pas encore confirmées sont identifiées comme des points à préciser. Elles ne doivent pas
être considérées comme définitives.

Le document sera mis à jour au fur et à mesure de l'évolution de l'implémentation et de la validation des besoins.

## 2. Conventions de modélisation

### 2.1 Convention linguistique et nomenclature

Les noms techniques des modèles, des attributs et des collections MongoDB utilisent l'anglais.

Cette convention s'applique notamment :

- Aux noms des modèles (`Collaborator`, `Agency`, `Tool`, etc.).
- Aux noms des attributs (`firstName`, `agencyCode`, `onboardingCompleted`, etc.).
- Aux noms des collections MongoDB (`collaborators`, `agencies`, `tools`, etc.).
- Aux noms des objets embarqués (`Tag`, `ToolPreference`, `PersonalTool`, etc.).

Les descriptions fonctionnelles et la documentation destinée aux équipes Alltech restent rédigées en français.

Les noms de collections utilisent le pluriel et suivent la convention `snake_case` lorsque plusieurs mots sont
nécessaires.

### 2.2 Identifiants des documents

Les identifiants MongoDB sont représentés par le champ `_id`.

Le type utilisé pour les identifiants de cette conception est `String`.

Selon le modèle, l'identifiant peut correspondre à :

- Un identifiant métier défini par l'application.
- Un identifiant provenant d'un système externe.
- Un identifiant lisible et stable choisi pour le document.

Les conventions retenues pour les identifiants sont les suivantes :

| Modèle         | Identifiant MongoDB | Convention                                                   |
|----------------|---------------------|--------------------------------------------------------------|
| `Collaborator` | `_id`               | Identifiant Active Directory du collaborateur                |
| `Agency`       | `_id`               | Identifiant métier basé sur le nom de la ville en majuscules |
| `Tool`         | `_id`               | Identifiant métier de l'outil en majuscules                  |
| `Notification` | `_id`               | Identifiant de la notification                               |
| `AuditLog`     | `_id`               | Identifiant de l'entrée du journal                           |

Les identifiants métier doivent rester stables afin de préserver la cohérence des références entre les documents.

### 2.3 Références entre documents

Les associations entre les collections indépendantes sont représentées par des identifiants de type `String`.

Ces références sont logiques : MongoDB ne garantit pas automatiquement l'existence du document référencé.

La cohérence des références doit donc être contrôlée par la logique applicative lorsque cela est nécessaire.

Les références prévues dans la nouvelle architecture comprennent notamment :

- `Collaborator.agencyCode` : information permettant d'identifier l'agence de rattachement du collaborateur.
- `ToolPreference.toolId` : référence vers un outil officiel de la collection `tools`.
- `Notification.collaboratorId` : référence vers le collaborateur destinataire de la notification.
- `AuditLog.entityType` et `AuditLog.entityId` : identification générique de l'entité concernée par une modification.

La correspondance exacte entre `Collaborator.agencyCode` et l'identifiant `_id` de `Agency` reste à confirmer.

### 2.4 Documents embarqués

Les informations directement liées à un document parent peuvent être stockées sous forme d'objets embarqués.

Dans cette conception, les objets suivants sont intégrés au document `Collaborator` :

- `Tag`
- `ToolPreference`
- `PersonalTool`

Ces objets ne possèdent pas de collection MongoDB indépendante.

Leur cycle de vie est lié à celui du document `Collaborator` qui les contient.

Cette organisation permet de récupérer les informations propres à un collaborateur sans devoir interroger plusieurs
collections pour chaque élément de son profil.

### 2.5 Valeurs par défaut et initialisation des listes

Les champs disposant d'une valeur par défaut doivent être initialisés lors de la création du document.

Les principales conventions sont les suivantes :

- `Collaborator.onboardingCompleted` : `false` par défaut.
- `Collaborator.tags` : liste vide par défaut.
- `Collaborator.toolPreferences` : liste vide par défaut.
- `Collaborator.personalTools` : liste vide par défaut.
- `ToolPreference.visible` : `true` par défaut.
- `ToolPreference.position` : `0` par défaut.
- `PersonalTool.visible` : `true` par défaut.
- `PersonalTool.position` : `0` par défaut.
- `Notification.read` : `false` par défaut.
- Les dates de création sont initialisées automatiquement lorsque cela est prévu par le modèle.

Les valeurs par défaut doivent être cohérentes entre les modèles Java, les règles de persistance et les données
initiales.

### 2.6 Validation des données

Les contraintes de validation des modèles Java utilisent Jakarta Validation lorsque cela est applicable.

Les principales annotations utilisées comprennent :

| Annotation    | Objectif                                                                     |
|---------------|------------------------------------------------------------------------------|
| `@NotNull`    | Interdire une valeur nulle                                                   |
| `@NotBlank`   | Imposer une chaîne non nulle contenant au moins un caractère non blanc       |
| `@Email`      | Vérifier le format d'une adresse e-mail                                      |
| `@Min`        | Définir une valeur numérique minimale                                        |
| `@DecimalMin` | Définir une borne numérique minimale                                         |
| `@DecimalMax` | Définir une borne numérique maximale                                         |
| `@Valid`      | Déclencher la validation en cascade d'un objet ou d'une collection embarquée |

Les règles détaillées sont documentées dans la description de chaque modèle.

La présence d'une annotation dans un modèle ne garantit pas à elle seule son exécution lors de chaque opération de
persistance. La validation doit être intégrée explicitement au processus applicatif lorsque cela est nécessaire.

### 2.7 Gestion des dates et des heures

Les dates et les horodatages doivent utiliser des types Java adaptés à leur signification.

- `LocalDate` représente une date sans information d'heure ni de fuseau horaire.
- `Instant` représente un instant précis sur la ligne du temps.

Les champs de date et d'heure des modèles doivent utiliser une convention cohérente avec leur besoin fonctionnel.

### 2.8 Collections indépendantes et objets embarqués

La nouvelle architecture distingue deux formes principales de stockage :

- **Collections indépendantes :** utilisées pour les documents ayant une existence propre ou des données partagées entre
  plusieurs éléments de l'application.
- **Objets embarqués :** utilisés pour les informations directement rattachées à un document parent et dont le cycle de
  vie dépend de celui-ci.

Les objets embarqués ne doivent pas être transformés en collections indépendantes sans justification fonctionnelle ou
technique.

De même, une collection indépendante ne doit être introduite que lorsqu'un besoin de partage, de gestion autonome ou de
cycle de vie distinct le justifie.

## 3. Vue d'ensemble des collections

La base de données `eca` repose sur cinq collections MongoDB indépendantes.

Elles sont organisées autour du document `Collaborator`, qui centralise les informations propres à chaque collaborateur,
tandis que les autres collections conservent les données partagées ou gérées séparément.

### 3.1 Profils collaborateurs

| Collection      | Modèle         | Rôle dans la base                                    |
|-----------------|----------------|------------------------------------------------------|
| `collaborators` | `Collaborator` | Profils des collaborateurs et informations associées |

Le document `Collaborator` constitue le modèle central de l'application.

Il regroupe les informations d'identification, les coordonnées professionnelles, le rattachement à une agence, l'état de
l'onboarding et les données propres au profil.

Il contient également trois types d'objets embarqués :

- `Tag` : informations qualifiant le profil, comme les professions, compétences, expertises, clients ou missions.
- `ToolPreference` : préférences individuelles concernant l'affichage des outils officiels.
- `PersonalTool` : outils personnels ajoutés par le collaborateur.

### 3.2 Organisation des agences

| Collection | Modèle   | Rôle dans la base                          |
|------------|----------|--------------------------------------------|
| `agencies` | `Agency` | Informations relatives aux agences Alltech |

La collection `agencies` conserve les informations propres aux agences.

Elle est indépendante afin de permettre la gestion centralisée de ces informations et leur éventuelle réutilisation par
d'autres applications.

Les collaborateurs conservent une information de rattachement à leur agence dans leur propre document.

### 3.3 Catalogue des outils internes

| Collection | Modèle | Rôle dans la base                      |
|------------|--------|----------------------------------------|
| `tools`    | `Tool` | Catalogue officiel des outils internes |

La collection `tools` contient les informations des outils officiellement mis à disposition des collaborateurs.

Les préférences d'affichage de ces outils sont conservées dans les objets `ToolPreference` embarqués dans les documents
`Collaborator`.

Les outils personnels ajoutés par les collaborateurs sont également stockés dans leur profil, sous forme d'objets
`PersonalTool`. Ils ne font pas partie du catalogue officiel.

### 3.4 Notifications

| Collection      | Modèle         | Rôle dans la base                                        |
|-----------------|----------------|----------------------------------------------------------|
| `notifications` | `Notification` | Notifications individuelles destinées aux collaborateurs |

Chaque notification est conservée dans un document indépendant et associée à un collaborateur destinataire.

Cette organisation permet de gérer les notifications indépendamment des profils collaborateurs.

### 3.5 Journalisation et traçabilité

| Collection   | Modèle     | Rôle dans la base                                           |
|--------------|------------|-------------------------------------------------------------|
| `audit_logs` | `AuditLog` | Historique des modifications et informations de traçabilité |

La collection `audit_logs` est destinée à conserver les informations relatives aux modifications effectuées sur les
données de l'application.

Le modèle prévoit notamment l'identification de l'entité concernée, de l'auteur et de la date de modification.

Les règles détaillées de journalisation restent à préciser.

### 3.6 Synthèse de la structure

La nouvelle architecture comprend :

- **5 collections indépendantes** : `collaborators`, `agencies`, `tools`, `notifications` et `audit_logs`.
- **3 types d'objets embarqués dans `Collaborator`** : `Tag`, `ToolPreference` et `PersonalTool`.
- **Aucune collection d'association dédiée** dans le modèle actuel.

Les anciennes collections de référentiels et d'associations ne font plus partie de cette architecture. Les informations
correspondantes sont désormais regroupées dans les tags du collaborateur lorsque cela répond au besoin fonctionnel.

Cette organisation réduit le nombre de collections et limite les références entre documents, tout en conservant une
séparation pour les données ayant une gestion indépendante.

## 4. Description des modèles

### 4.1 Collaborator

**Collection :** `collaborators`  
**Type :** Document indépendant

#### Objectif

Le modèle `Collaborator` représente un collaborateur Alltech et constitue le document central de l'espace collaboratif
ECA.

Il regroupe les informations d'identification, les coordonnées professionnelles, le rattachement à une agence, les
informations de présentation et les préférences propres au collaborateur.

Les données liées aux tags, aux outils officiels et aux outils personnels sont intégrées directement dans le document
sous forme d'objets embarqués.

Chaque collaborateur est identifié par son identifiant Active Directory, utilisé comme identifiant MongoDB.

Les collaborateurs sont visibles dans l'annuaire dès la création de leur compte, même lorsque leur onboarding n'est pas
terminé.

#### Choix de conception

- L'identifiant Active Directory est utilisé comme identifiant MongoDB (`_id`).
- Aucun identifiant ECA supplémentaire n'est créé.
- L'agence de rattachement est représentée par `agencyCode`.
- Les professions, compétences, expertises, clients et missions sont représentés par un système unifié de tags.
- Les tags sont embarqués dans le document `Collaborator`.
- Les préférences d'affichage des outils officiels sont stockées dans le document `Collaborator`.
- Les outils personnels sont également embarqués dans le document `Collaborator`.
- Les informations relatives aux outils officiels restent dans la collection indépendante `tools`.
- Les notifications restent dans la collection indépendante `notifications`.
- Les rôles et habilitations ne sont pas stockés dans `Collaborator` : leur gestion reste externe à ECA.
- `onboardingCompleted` permet de connaître l'état d'avancement de l'onboarding sans conditionner la visibilité du
  collaborateur dans l'annuaire.

#### Structure du document

Collection MongoDB : `collaborators`

| Champ MongoDB         | Propriété Java        | Type                 | Obligatoire | Description                                    |
|-----------------------|-----------------------|----------------------|-------------|------------------------------------------------|
| `_id`                 | `adIdentifier`        | String               | Oui         | Identifiant Active Directory du collaborateur  |
| `firstName`           | `firstName`           | String               | Oui         | Prénom du collaborateur                        |
| `lastName`            | `lastName`            | String               | Oui         | Nom du collaborateur                           |
| `email`               | `email`               | String               | Oui         | Adresse e-mail professionnelle                 |
| `agencyCode`          | `agencyCode`          | String               | Oui         | Code métier de l'agence de rattachement        |
| `presentation`        | `presentation`        | String               | Non         | Présentation personnelle du collaborateur      |
| `photoUrl`            | `photoUrl`            | String               | Non         | URL de la photo du collaborateur               |
| `onboardingCompleted` | `onboardingCompleted` | boolean              | Oui         | Indique si l'onboarding est terminé            |
| `tags`                | `tags`                | List<Tag>            | Oui         | Tags associés au collaborateur                 |
| `toolPreferences`     | `toolPreferences`     | List<ToolPreference> | Oui         | Préférences d'affichage des outils officiels   |
| `personalTools`       | `personalTools`       | List<PersonalTool>   | Oui         | Outils personnels ajoutés par le collaborateur |

Les listes `tags`, `toolPreferences` et `personalTools` sont initialisées avec des listes vides.

Le champ `onboardingCompleted` est initialisé à `false`.

**Remarque sur l'identifiant :** dans le modèle Java, la propriété `adIdentifier` est utilisée pour représenter
l'identifiant Active Directory. Elle est mappée sur le champ `_id` de MongoDB.

#### Tag

**Type :** Objet embarqué dans `Collaborator`  
**Collection indépendante :** Aucune

Le modèle `Tag` représente une information qualifiant le profil d'un collaborateur.

Il repose sur une structure générique composée de deux champs.

| Champ   | Type   | Obligatoire | Description   |
|---------|--------|-------------|---------------|
| `type`  | String | Oui         | Type de tag   |
| `value` | String | Oui         | Valeur du tag |

Exemples de types envisagés :

- `profession`
- `competence`
- `client`
- `mission`
- `expertise`
- `solicitable`

Ces valeurs sont illustratives. La liste définitive des types autorisés et leurs règles métier restent à confirmer.

Les tags sont stockés directement dans le tableau `tags` du document `Collaborator`.

#### ToolPreference

**Type :** Objet embarqué dans `Collaborator`  
**Collection indépendante :** Aucune

Le modèle `ToolPreference` représente les préférences individuelles d'affichage d'un outil officiel.

| Champ      | Type    | Obligatoire | Description                                  |
|------------|---------|-------------|----------------------------------------------|
| `toolId`   | String  | Oui         | Identifiant de l'outil officiel dans `tools` |
| `visible`  | boolean | Oui         | Indique si l'outil doit être affiché         |
| `position` | int     | Oui         | Position d'affichage de l'outil              |

Valeurs par défaut :

- `visible` : `true`
- `position` : `0`

Le champ `toolId` permet de retrouver les informations officielles de l'outil dans la collection `tools`.

Aucune information descriptive de l'outil n'est dupliquée dans les préférences.

#### PersonalTool

**Type :** Objet embarqué dans `Collaborator`  
**Collection indépendante :** Aucune

Le modèle `PersonalTool` représente un outil personnel ajouté par un collaborateur.

| Champ         | Type    | Obligatoire | Description                          |
|---------------|---------|-------------|--------------------------------------|
| `name`        | String  | Oui         | Nom de l'outil personnel             |
| `description` | String  | Non         | Description de l'outil               |
| `url`         | String  | Oui         | URL d'accès à l'outil                |
| `visible`     | boolean | Oui         | Indique si l'outil doit être affiché |
| `position`    | int     | Oui         | Position d'affichage de l'outil      |

Valeurs par défaut :

- `visible` : `true`
- `position` : `0`

Les outils personnels sont stockés directement dans le document `Collaborator` et ne font pas partie du catalogue
officiel `tools`.

#### Validation

Les contraintes Jakarta Validation prévues pour le modèle sont les suivantes.

**Collaborator**

| Champ                 | Validation            | Règle                                    |
|-----------------------|-----------------------|------------------------------------------|
| `adIdentifier`        | `@NotBlank`           | Identifiant Active Directory obligatoire |
| `firstName`           | `@NotBlank`           | Prénom obligatoire                       |
| `lastName`            | `@NotBlank`           | Nom obligatoire                          |
| `email`               | `@NotBlank`, `@Email` | Adresse e-mail obligatoire et valide     |
| `agencyCode`          | `@NotBlank`           | Code agence obligatoire                  |
| `presentation`        | Aucune contrainte     | Facultatif                               |
| `photoUrl`            | Aucune contrainte     | Facultatif                               |
| `onboardingCompleted` | Valeur par défaut     | `false`                                  |
| `tags`                | `@Valid`              | Validation en cascade des éléments       |
| `toolPreferences`     | `@Valid`              | Validation en cascade des éléments       |
| `personalTools`       | `@Valid`              | Validation en cascade des éléments       |

Les trois listes sont initialisées vides lorsqu'elles ne sont pas renseignées.

**Tag**

| Champ   | Validation  | Règle                           |
|---------|-------------|---------------------------------|
| `type`  | `@NotBlank` | Le type ne peut pas être vide   |
| `value` | `@NotBlank` | La valeur ne peut pas être vide |

**ToolPreference**

| Champ      | Validation        | Règle                                    |
|------------|-------------------|------------------------------------------|
| `toolId`   | `@NotBlank`       | L'identifiant de l'outil est obligatoire |
| `visible`  | Valeur par défaut | `true`                                   |
| `position` | `@Min(0)`         | Position positive ou nulle               |

**PersonalTool**

| Champ         | Validation        | Règle                      |
|---------------|-------------------|----------------------------|
| `name`        | `@NotBlank`       | Le nom est obligatoire     |
| `description` | Aucune contrainte | Facultatif                 |
| `url`         | `@NotBlank`       | L'URL est obligatoire      |
| `visible`     | Valeur par défaut | `true`                     |
| `position`    | `@Min(0)`         | Position positive ou nulle |

Aucune longueur maximale n'est définie pour les champs texte.

Aucune validation spécifique du format des URL n'est actuellement prévue.

La cohérence de `agencyCode` avec la collection `agencies` et celle de `toolId` avec la collection `tools` doivent être
contrôlées par la logique applicative lorsque nécessaire. MongoDB n'impose pas de clés étrangères.

#### Visibilité dans l'annuaire

La visibilité d'un collaborateur dans l'annuaire ne dépend pas de l'état de son onboarding.

Un collaborateur doit pouvoir apparaître dans l'annuaire dès que son compte Active Directory est créé, même si
`onboardingCompleted` vaut `false`.

Le champ `onboardingCompleted` sert uniquement à suivre l'avancement de la complétion du profil.

#### Persistance

- Repository : `CollaboratorRepository`
- Collection MongoDB : `collaborators`
- Identifiant MongoDB : `String` (identifiant Active Directory)
- Les opérations CRUD standard sont fournies par `MongoRepository`.

#### Tests

Les tests du modèle et des objets embarqués doivent couvrir les cas suivants :

**CollaboratorTest**

- Initialisation avec le constructeur.
- Valeurs par défaut.
- Validation d'un collaborateur correctement renseigné.
- Rejet des champs obligatoires manquants ou vides.
- Rejet d'une adresse e-mail invalide.
- Acceptation des champs facultatifs non renseignés.
- Initialisation des listes vides.
- Validation en cascade des objets embarqués.

**TagTest**

- Validation des champs obligatoires et rejet des valeurs vides.

**ToolPreferenceTest**

- Validation de l'identifiant de l'outil.
- Vérification des valeurs par défaut.
- Vérification de la contrainte sur la position.

**PersonalToolTest**

- Validation des champs obligatoires.
- Acceptation d'un outil sans description.
- Vérification des valeurs par défaut.
- Vérification de la contrainte sur la position.

**CollaboratorRepositoryTest**

- Enregistrement et récupération d'un collaborateur.
- Recherche d'un collaborateur inexistant.
- Modification d'un document existant.
- Suppression par identifiant.
- Vérification de l'existence d'un collaborateur.
- Persistance des structures embarquées (`tags`, `toolPreferences` et `personalTools`).

Le statut d'exécution des tests doit correspondre aux résultats réellement observés dans le projet.

### 4.2 Agency

**Collection :** `agencies`  
**Type :** Document indépendant

#### Objectif

Le modèle `Agency` représente une agence Alltech.

La collection `agencies` conserve les informations d'identification et de localisation des agences.

Elle reste indépendante afin de permettre sa réutilisation éventuelle par d'autres applications, notamment pour la
gestion des bureaux et des salles de réunion.

#### Choix de conception

- L'identifiant MongoDB (`_id`) est un identifiant métier basé sur le nom de la ville de l'agence, écrit en majuscules
  (ex. : `NIORT`, `NANTES`, `BORDEAUX`).
- Aucun champ `code` supplémentaire n'est conservé dans le modèle actuel.
- Aucun numéro ou nom de département n'est utilisé comme identifiant.
- L'adresse postale est obligatoire et intégrée directement au document.
- Les coordonnées GPS sont facultatives et intégrées directement au document.
- Le pays n'est pas conservé comme attribut distinct dans le modèle actuel.

#### Structure du document

Collection MongoDB : `agencies`

| Champ      | Type          | Obligatoire | Description                                       |
|------------|---------------|-------------|---------------------------------------------------|
| `_id`      | String        | Oui         | Identifiant métier de l'agence, basé sur la ville |
| `name`     | String        | Oui         | Nom de l'agence                                   |
| `address`  | AgencyAddress | Oui         | Adresse postale de l'agence                       |
| `location` | GeoLocation   | Non         | Coordonnées GPS de l'agence                       |

#### AgencyAddress

**Type :** Objet embarqué dans `Agency`  
**Collection indépendante :** Aucune

L'objet `AgencyAddress` regroupe les informations relatives à l'adresse postale de l'agence.

| Champ           | Type   | Obligatoire | Description     |
|-----------------|--------|-------------|-----------------|
| `streetAddress` | String | Oui         | Adresse postale |
| `postalCode`    | String | Oui         | Code postal     |
| `city`          | String | Oui         | Ville           |

L'adresse est stockée directement dans le document `Agency`.

#### GeoLocation

**Type :** Objet embarqué dans `Agency`  
**Collection indépendante :** Aucune

L'objet `GeoLocation` contient les coordonnées géographiques de l'agence.

| Champ       | Type   | Obligatoire              | Description            |
|-------------|--------|--------------------------|------------------------|
| `latitude`  | Double | Oui si `location` existe | Latitude géographique  |
| `longitude` | Double | Oui si `location` existe | Longitude géographique |

Les coordonnées sont facultatives au niveau de l'agence. Toutefois, lorsque l'objet `location` est renseigné, les deux
coordonnées doivent être présentes.

#### Validation

Les contraintes Jakarta Validation prévues sont les suivantes.

**Agency**

| Champ      | Validation           | Règle                                                |
|------------|----------------------|------------------------------------------------------|
| `name`     | `@NotBlank`          | Le nom de l'agence est obligatoire                   |
| `address`  | `@NotNull`, `@Valid` | L'adresse est obligatoire et ses champs sont validés |
| `location` | `@Valid`             | Facultatif ; validation en cascade si renseigné      |

**AgencyAddress**

| Champ           | Validation  | Règle                                   |
|-----------------|-------------|-----------------------------------------|
| `streetAddress` | `@NotBlank` | L'adresse postale ne peut pas être vide |
| `postalCode`    | `@NotBlank` | Le code postal ne peut pas être vide    |
| `city`          | `@NotBlank` | La ville ne peut pas être vide          |

**GeoLocation**

| Champ       | Validation                                                  | Règle                                |
|-------------|-------------------------------------------------------------|--------------------------------------|
| `latitude`  | `@NotNull`, `@DecimalMin("-90.0")`, `@DecimalMax("90.0")`   | Latitude comprise entre -90 et 90    |
| `longitude` | `@NotNull`, `@DecimalMin("-180.0")`, `@DecimalMax("180.0")` | Longitude comprise entre -180 et 180 |

#### Identifiant et rattachement des collaborateurs

L'identifiant `_id` de l'agence est construit à partir du nom de sa ville en majuscules.

Le document `Collaborator` utilise quant à lui un champ `agencyCode` pour représenter le rattachement à une agence.

La correspondance entre `agencyCode` et l'identifiant `_id` de `Agency` reste à confirmer. Les deux champs ne doivent
pas être considérés comme équivalents tant que cette règle n'a pas été validée avec Alltech.

#### Persistance

- Repository : `AgencyRepository`
- Collection MongoDB : `agencies`
- Identifiant MongoDB : `String`
- Les opérations CRUD standard sont fournies par `MongoRepository`.

#### Tests

Les tests du modèle et du repository doivent couvrir les cas suivants :

**AgencyTest**

- Validation d'une agence correctement renseignée.
- Rejet d'un nom absent ou vide.
- Rejet d'une adresse absente.
- Validation en cascade de l'adresse.
- Acceptation d'une agence sans coordonnées GPS.
- Validation des coordonnées lorsqu'elles sont renseignées.

**AgencyAddressTest**

- Validation des champs obligatoires.
- Rejet des champs absents ou vides.

**GeoLocationTest**

- Acceptation de coordonnées dans les limites autorisées.
- Rejet d'une latitude inférieure à -90 ou supérieure à 90.
- Rejet d'une longitude inférieure à -180 ou supérieure à 180.
- Rejet d'une coordonnée manquante lorsque l'objet est présent.

**AgencyRepositoryTest**

- Enregistrement et récupération d'une agence.
- Recherche d'une agence inexistante.
- Modification d'un document existant.
- Suppression par identifiant.
- Persistance des objets embarqués `address` et `location`.

Le statut d'exécution des tests doit correspondre aux résultats réellement observés dans le projet.

### 4.3 Tool

**Collection :** `tools`  
**Type :** Document indépendant

#### Objectif

Le modèle `Tool` représente un outil officiel mis à disposition des collaborateurs Alltech.

Les outils officiels sont gérés centralement par les ressources humaines (RH) et stockés dans une collection
indépendante.

Cette collection constitue le catalogue commun des outils disponibles dans ECA. Tous les collaborateurs ont accès à
l'ensemble de ce catalogue.

#### Choix de conception

- Une collection `tools` regroupe les outils officiels.
- Chaque outil possède un identifiant métier significatif, écrit en majuscules (ex. : `TEAMS`, `MOOCIT`, `ELEVO`).
- L'identifiant métier est utilisé directement comme identifiant MongoDB (`_id`).
- Aucun identifiant technique supplémentaire n'est nécessaire.
- Aucune catégorie ni collection de catégories n'est conservée.
- Aucun champ `active` n'est nécessaire.
- Un outil officiel peut être supprimé directement du catalogue.
- Les outils personnels ajoutés par les collaborateurs ne font pas partie de cette collection.
- Les préférences individuelles d'affichage des outils officiels, notamment leur visibilité et leur position, sont
  conservées dans les objets `ToolPreference` du document `Collaborator`.

#### Structure du document

Collection MongoDB : `tools`

| Champ         | Type   | Obligatoire | Description                          |
|---------------|--------|-------------|--------------------------------------|
| `_id`         | String | Oui         | Identifiant métier unique de l'outil |
| `name`        | String | Oui         | Nom officiel de l'outil              |
| `description` | String | Non         | Description de l'outil               |
| `url`         | String | Oui         | URL d'accès à l'outil                |

L'identifiant métier est utilisé directement comme identifiant MongoDB (`_id`).

Exemple de document :

```json
{
  "_id": "TEAMS",
  "name": "Microsoft Teams",
  "description": "Outil de communication et de collaboration",
  "url": "https://teams.microsoft.com"
}
```

Cet exemple est uniquement illustratif.

#### Association avec les collaborateurs

Les informations officielles des outils sont conservées dans la collection `tools`, qui constitue un catalogue commun à
tous les collaborateurs.

Chaque collaborateur dispose de l'ensemble des outils officiels de ce catalogue. Son document `Collaborator` peut
contenir des objets `ToolPreference` permettant de personnaliser l'affichage de ces outils.

Chaque objet `ToolPreference` contient le champ `toolId`, qui correspond à l'identifiant `_id` de l'outil dans la
collection `tools`.

Les préférences individuelles permettent notamment de définir la visibilité et la position d'affichage de chaque outil.
Elles ne modifient pas les informations officielles conservées dans le document `Tool`.

Cette séparation évite de dupliquer les informations du catalogue officiel dans chaque profil collaborateur.

Les outils personnels ajoutés par un collaborateur sont conservés séparément dans sa liste `personalTools` et ne font
pas partie du catalogue officiel.

#### Validation

Les contraintes Jakarta Validation prévues sont les suivantes :

| Champ         | Validation        | Règle                               |
|---------------|-------------------|-------------------------------------|
| `_id`         | `@NotBlank`       | L'identifiant ne peut pas être vide |
| `name`        | `@NotBlank`       | Le nom est obligatoire              |
| `description` | Aucune contrainte | Facultatif                          |
| `url`         | `@NotBlank`       | L'URL est obligatoire               |

Les identifiants suivent la convention de nommage en majuscules. Cette convention est appliquée lors de la définition
des identifiants, sans contrainte de validation spécifique dans le modèle.

Aucune validation supplémentaire du format de l'URL n'est actuellement implémentée.

#### Persistance

- Repository : `ToolRepository`
- Collection MongoDB : `tools`
- Identifiant MongoDB : `String`
- Les opérations CRUD standard sont fournies par `MongoRepository`.
- La suppression directe d'un outil est possible via son identifiant.

#### Tests

Les tests du repository et du modèle doivent couvrir les cas suivants :

**ToolRepositoryTest**

- Enregistrement et récupération d'un outil.
- Enregistrement d'un outil sans description.
- Suppression directe d'un outil par son identifiant.

**ToolTest**

- Validation d'un outil correctement renseigné.
- Rejet d'un identifiant vide.
- Rejet d'un nom vide.
- Rejet d'une URL vide.
- Acceptation d'un outil sans description.

Le statut d'exécution des tests doit correspondre aux résultats réellement observés dans le projet.

### 4.4 Notification

**Collection :** `notifications`  
**Type :** Document indépendant

#### Objectif

Le modèle `Notification` représente un message destiné à un collaborateur.

La collection `notifications` permet de conserver les notifications indépendamment des documents `Collaborator`.

Chaque notification est destinée à un seul collaborateur. Un collaborateur peut recevoir plusieurs notifications.

#### Choix de conception

- Les notifications sont stockées dans une collection indépendante.
- Chaque notification possède un seul destinataire.
- Le destinataire est identifié par `collaboratorId`.
- Le statut de lecture est conservé dans le champ `read`.
- La date de création est représentée par un `Instant`.
- Le champ `read` est initialisé à `false`.
- Le champ `createdAt` est initialisé automatiquement lors de la création de l'objet.
- Aucun champ `link` n'est conservé dans le modèle actuel.
- Aucun mécanisme de suppression automatique lié à une durée de conservation n'est prévu dans la conception actuelle.

#### Structure du document

Collection MongoDB : `notifications`

| Champ            | Type Java | Obligatoire | Description                               |
|------------------|-----------|-------------|-------------------------------------------|
| `_id`            | String    | Oui         | Identifiant de la notification            |
| `collaboratorId` | String    | Oui         | Identifiant du collaborateur destinataire |
| `type`           | String    | Oui         | Catégorie de notification                 |
| `message`        | String    | Oui         | Contenu de la notification                |
| `read`           | boolean   | Oui         | Indique si la notification a été lue      |
| `createdAt`      | Instant   | Oui         | Date et heure de création                 |

Le champ `read` est initialisé à `false` lors de la création d'une notification.

Le champ `createdAt` est automatiquement initialisé lors de la création de l'objet `Notification`.

#### Association avec les collaborateurs

Le champ `collaboratorId` identifie le collaborateur destinataire.

Il correspond à l'identifiant MongoDB (`_id`) d'un document de la collection `collaborators`.

Cette association est une référence logique. La cohérence du destinataire doit être vérifiée par la logique applicative
lorsque nécessaire.

#### Validation

Les contraintes Jakarta Validation prévues sont les suivantes :

| Champ            | Validation        | Règle                               |
|------------------|-------------------|-------------------------------------|
| `_id`            | `@NotBlank`       | L'identifiant ne peut pas être vide |
| `collaboratorId` | `@NotBlank`       | Le destinataire doit être renseigné |
| `type`           | `@NotBlank`       | Le type doit être renseigné         |
| `message`        | `@NotBlank`       | Le message doit être renseigné      |
| `read`           | Valeur par défaut | `false`                             |
| `createdAt`      | `@NotNull`        | La date de création est obligatoire |

Aucune contrainte supplémentaire n'est actuellement définie concernant :

- Les valeurs autorisées pour `type`.
- La longueur maximale de `message`.
- La durée de conservation des notifications.

#### Persistance

- Repository : `NotificationRepository`
- Collection MongoDB : `notifications`
- Identifiant MongoDB : `String`
- Les opérations CRUD standard sont fournies par `MongoRepository`.

Aucune méthode de recherche personnalisée n'est définie dans le modèle actuel.

#### Tests

Les tests du repository et du modèle doivent couvrir les cas suivants :

**NotificationRepositoryTest**

- Enregistrement et récupération d'une notification.
- Enregistrement et récupération de plusieurs notifications.
- Modification du statut de lecture.
- Suppression d'une notification par son identifiant.
- Vérification de l'existence d'une notification.

**NotificationTest**

- Validation des champs obligatoires.
- Rejet des identifiants, destinataires, types ou messages vides.
- Vérification de la valeur initiale de `read`.
- Vérification de l'initialisation automatique de `createdAt`.

Le statut d'exécution des tests doit correspondre aux résultats réellement observés dans le projet.

### 4.5 AuditLog

**Collection :** `audit_logs`  
**Type :** Document indépendant

#### Objectif

Le modèle `AuditLog` représente une entrée du journal d'audit de l'application ECA.

Il permet de conserver une trace des modifications effectuées sur les données de l'application, en identifiant
notamment :

- Le type d'entité concernée.
- L'identifiant de l'entité modifiée.
- L'action effectuée.
- Le champ concerné, lorsque la modification porte sur un champ particulier.
- L'ancienne et la nouvelle valeur, lorsque ces informations sont disponibles.
- L'auteur de la modification.
- La date et l'heure de la modification.

La collection `audit_logs` est indépendante des collections métier afin de conserver les informations de traçabilité
séparément des documents concernés.

#### Choix de conception

- Chaque entrée d'audit est stockée dans un document indépendant.
- L'entité concernée est identifiée de manière générique par `entityType` et `entityId`.
- Le champ `action` permet de préciser la nature de l'opération enregistrée.
- Les informations relatives à un champ modifié (`fieldName`, `oldValue` et `newValue`) sont facultatives.
- `changedBy` identifie l'auteur de la modification.
- `changedAt` utilise le type `Instant`.
- Les règles de journalisation et les événements à tracer restent à définir.

#### Structure du document

Collection MongoDB : `audit_logs`

| Champ        | Type Java | Obligatoire | Description                          |
|--------------|-----------|-------------|--------------------------------------|
| `_id`        | String    | Oui         | Identifiant de l'entrée du journal   |
| `entityType` | String    | À confirmer | Type de l'entité concernée           |
| `entityId`   | String    | À confirmer | Identifiant de l'entité modifiée     |
| `action`     | String    | À confirmer | Nature de l'opération enregistrée    |
| `fieldName`  | String    | Non         | Nom du champ modifié                 |
| `oldValue`   | String    | Non         | Ancienne valeur du champ             |
| `newValue`   | String    | Non         | Nouvelle valeur du champ             |
| `changedBy`  | String    | À confirmer | Identifiant ou référence de l'auteur |
| `changedAt`  | Instant   | À confirmer | Date et heure de la modification     |

Les champs `fieldName`, `oldValue` et `newValue` peuvent être absents lorsqu'une entrée d'audit ne correspond pas à la
modification d'un champ particulier.

#### Identification de l'entité concernée

Les champs `entityType` et `entityId` permettent d'identifier génériquement le document concerné par une modification.

Cette organisation évite de créer une relation spécifique entre `AuditLog` et chaque collection métier.

L'identification de l'entité repose sur les deux informations suivantes :

- `entityType` : désigne le type de document concerné.
- `entityId` : contient l'identifiant MongoDB du document concerné.

La liste des valeurs autorisées pour `entityType` reste à définir.

#### Identification de l'action

Le champ `action` décrit la nature de l'opération enregistrée.

Les valeurs autorisées et leur convention de nommage restent à définir avec Alltech.

Il faudra notamment préciser quelles opérations doivent générer une entrée d'audit et si les créations, modifications et
suppressions doivent être traitées de manière distincte.

#### Valeurs historisées

Les champs `fieldName`, `oldValue` et `newValue` permettent de conserver les informations relatives à une modification
précise.

Les champs `oldValue` et `newValue` sont actuellement prévus sous forme de chaînes de caractères.

La nécessité de prendre en charge des valeurs structurées ou des modifications portant sur plusieurs champs devra être
évaluée lors de la définition des règles d'audit.

#### Validation

Les contraintes de validation du modèle restent à préciser.

Les points suivants doivent notamment être définis :

- Les champs obligatoires pour chaque entrée d'audit.
- Les valeurs autorisées pour `entityType` et `action`.
- Le format de l'identifiant conservé dans `changedBy`.
- Les règles de cohérence entre `fieldName`, `oldValue` et `newValue`.
- Les éventuelles contraintes de conservation et d'intégrité des journaux.

#### Persistance

- Repository prévu : `AuditLogRepository`
- Collection MongoDB : `audit_logs`
- Identifiant MongoDB : `String`

Les opérations de persistance et les méthodes de recherche nécessaires devront être définies en fonction des besoins de
consultation des journaux.

#### Mécanisme de journalisation

La présence du modèle `AuditLog` ne signifie pas qu'un mécanisme automatique de journalisation est déjà implémenté.

Il reste à définir :

- Les opérations qui doivent générer une entrée d'audit.
- Les couches applicatives responsables de la création des entrées.
- Les informations à conserver selon le type d'opération.
- Les modalités de consultation des journaux.
- Les règles de conservation et de protection des données historisées.

Le modèle constitue le support de stockage prévu pour cette fonctionnalité. Son intégration dans les opérations métier
fera l'objet d'une étape de développement distincte.

## 5. Relations entre les modèles

La nouvelle architecture limite les relations entre collections indépendantes. Les informations directement liées à un
collaborateur sont principalement intégrées dans son document sous forme d'objets embarqués.

Les associations entre collections indépendantes reposent sur des identifiants de type `String`. Elles constituent des
références logiques et ne sont pas automatiquement contrôlées par MongoDB.

### 5.1 Relations liées aux collaborateurs

| Modèle source    | Attribut         | Modèle cible   | Relation                                                                                                    |
|------------------|------------------|----------------|-------------------------------------------------------------------------------------------------------------|
| `Collaborator`   | `agencyCode`     | `Agency`       | Identifie l'agence de rattachement du collaborateur. La correspondance avec `Agency._id` reste à confirmer. |
| `ToolPreference` | `toolId`         | `Tool`         | Référence un outil officiel de la collection `tools`.                                                       |
| `Notification`   | `collaboratorId` | `Collaborator` | Identifie le collaborateur destinataire de la notification.                                                 |

Un collaborateur peut posséder plusieurs préférences d'outils et recevoir plusieurs notifications.

Chaque notification est associée à un seul collaborateur.

### 5.2 Relations liées aux objets embarqués

Les objets suivants sont intégrés directement dans le document `Collaborator` :

| Objet embarqué   | Attribut parent   | Relation                                                                 |
|------------------|-------------------|--------------------------------------------------------------------------|
| `Tag`            | `tags`            | Regroupe les informations qualifiant le profil du collaborateur.         |
| `ToolPreference` | `toolPreferences` | Conserve les préférences individuelles d'affichage des outils officiels. |
| `PersonalTool`   | `personalTools`   | Conserve les outils personnels ajoutés par le collaborateur.             |

Ces objets ne possèdent pas de collection indépendante.

Leur cycle de vie est lié à celui du document `Collaborator`.

Les objets `Tag` ne référencent pas directement des collections de professions, compétences, clients ou missions. Ils
conservent uniquement les informations `type` et `value`.

### 5.3 Relation entre Collaborator et Agency

Le document `Collaborator` contient un attribut `agencyCode`, tandis que le document `Agency` utilise un identifiant
MongoDB (`_id`) basé sur le nom de la ville de l'agence en majuscules.

La correspondance entre ces deux informations n'est pas encore définie.

Il reste à confirmer avec Alltech si :

- `agencyCode` contient directement la valeur de `Agency._id`.
- Un autre mécanisme de correspondance doit être utilisé.
- Le modèle `Agency` doit évoluer pour intégrer un identifiant métier distinct.

Aucune relation définitive ne doit être considérée comme validée avant clarification de ce point.

### 5.4 Relation entre ToolPreference et Tool

Chaque objet `ToolPreference` contient un champ `toolId` permettant d'identifier un outil officiel dans la collection
`tools`.

Cette organisation sépare :

- Les informations communes et officielles de l'outil, conservées dans `Tool`.
- Les préférences individuelles du collaborateur, conservées dans `ToolPreference`.

Les informations descriptives de l'outil ne sont pas dupliquées dans le document `Collaborator`.

La cohérence de `toolId` avec un document existant dans `tools` doit être contrôlée par la logique applicative lorsque
nécessaire.

### 5.5 Relation entre Notification et Collaborator

Chaque document `Notification` contient un champ `collaboratorId` correspondant à l'identifiant MongoDB (`_id`) du
collaborateur destinataire.

Cette référence permet de retrouver les notifications associées à un profil.

La cohérence de cette référence doit être contrôlée par la logique applicative lorsque nécessaire.

### 5.6 Relation entre AuditLog et les entités métier

Le modèle `AuditLog` utilise deux champs pour identifier l'entité concernée par une modification :

- `entityType` : type de l'entité concernée.
- `entityId` : identifiant du document modifié.

Cette association est générique et peut concerner différentes collections de l'application.

Elle ne constitue pas une référence directe vers une collection unique.

Les types d'entités pouvant être journalisés restent à définir.

### 5.7 Synthèse des associations

Les relations prévues dans la nouvelle architecture sont les suivantes :

- **Collaborator – Agency :** rattachement d'un collaborateur à une agence par `agencyCode`, correspondance à confirmer.
- **Collaborator – Tool :** préférences individuelles d'outils via les objets embarqués `ToolPreference`.
- **Collaborator – Notification :** rattachement des notifications à leurs destinataires via `collaboratorId`.
- **AuditLog – Entité métier :** identification générique de l'entité modifiée via `entityType` et `entityId`.

Les tags, les préférences d'outils et les outils personnels sont intégrés directement dans les documents `Collaborator`.

Aucune collection d'association dédiée n'est nécessaire dans le modèle actuel.

## 6. Règles de validation et contraintes d'intégrité

Cette section regroupe les principales règles de validation et de cohérence applicables aux documents MongoDB de la base
ECA.

Les validations sont principalement définies dans les modèles Java à l'aide de Jakarta Validation. Certaines règles
nécessitent également des contrôles au niveau de la couche applicative.

### 6.1 Champs obligatoires

Les champs suivants doivent être renseignés lors de la création des documents.

| Modèle           | Champs obligatoires                                            |
|------------------|----------------------------------------------------------------|
| `Collaborator`   | `adIdentifier`, `firstName`, `lastName`, `email`, `agencyCode` |
| `Tag`            | `type`, `value`                                                |
| `ToolPreference` | `toolId`                                                       |
| `PersonalTool`   | `name`, `url`                                                  |
| `Agency`         | `name`, `address`                                              |
| `AgencyAddress`  | `streetAddress`, `postalCode`, `city`                          |
| `Tool`           | `_id`, `name`, `url`                                           |
| `Notification`   | `_id`, `collaboratorId`, `type`, `message`, `createdAt`        |
| `AuditLog`       | À définir                                                      |

Les champs facultatifs ne doivent pas être renseignés artificiellement lorsqu'aucune valeur n'est disponible.

### 6.2 Contraintes de format et de valeur

Les contraintes suivantes sont prévues :

- **Adresse e-mail :** le champ `Collaborator.email` doit être renseigné et respecter le format d'une adresse e-mail
  (`@NotBlank`, `@Email`).
- **Chaînes obligatoires :** les champs texte requis doivent contenir au moins un caractère non blanc (`@NotBlank`).
- **Position d'affichage :** les champs `position` de `ToolPreference` et `PersonalTool` doivent être positifs ou nuls
  (`@Min(0)`).
- **Coordonnées GPS :** la latitude doit être comprise entre -90 et 90, et la longitude entre -180 et 180.
- **Dates obligatoires :** les dates de création qui doivent être présentes sont validées avec `@NotNull`.

Aucune longueur maximale n'est actuellement définie pour les champs texte.

Aucune validation spécifique du format des URL n'est actuellement prévue.

### 6.3 Valeurs par défaut

Les valeurs par défaut prévues dans les modèles sont les suivantes :

| Modèle           | Champ                 | Valeur par défaut   |
|------------------|-----------------------|---------------------|
| `Collaborator`   | `onboardingCompleted` | `false`             |
| `Collaborator`   | `tags`                | Liste vide          |
| `Collaborator`   | `toolPreferences`     | Liste vide          |
| `Collaborator`   | `personalTools`       | Liste vide          |
| `ToolPreference` | `visible`             | `true`              |
| `ToolPreference` | `position`            | `0`                 |
| `PersonalTool`   | `visible`             | `true`              |
| `PersonalTool`   | `position`            | `0`                 |
| `Notification`   | `read`                | `false`             |
| `Notification`   | `createdAt`           | Instant de création |

Ces valeurs doivent être initialisées de manière cohérente lors de la création des objets Java et de leur persistance.

### 6.4 Validation des objets embarqués

Les objets embarqués dans `Collaborator` doivent être validés en cascade à l'aide de `@Valid`.

Cette validation concerne :

- Les éléments de la liste `tags`.
- Les éléments de la liste `toolPreferences`.
- Les éléments de la liste `personalTools`.

Les règles spécifiques à chaque objet sont décrites dans la section 4.1.

Pour `Agency`, l'objet `address` est obligatoire et doit être validé en cascade. L'objet `location` est facultatif, mais
ses coordonnées doivent être valides lorsqu'il est renseigné.

### 6.5 Cohérence des références entre collections

MongoDB ne garantit pas automatiquement l'existence des documents référencés par un identifiant.

La couche applicative doit assurer les vérifications nécessaires pour les associations suivantes :

| Référence                          | Vérification attendue                                                                          |
|------------------------------------|------------------------------------------------------------------------------------------------|
| `Collaborator.agencyCode`          | Vérifier la correspondance avec une agence, selon la règle d'identification qui sera confirmée |
| `ToolPreference.toolId`            | Vérifier l'existence de l'outil dans `tools`                                                   |
| `Notification.collaboratorId`      | Vérifier l'existence du collaborateur destinataire dans `collaborators`                        |
| `AuditLog.entityType` / `entityId` | Vérifier la cohérence selon les règles de journalisation qui seront définies                   |

La correspondance entre `agencyCode` et `Agency._id` reste à clarifier avant de pouvoir définir une règle de validation
définitive.

### 6.6 Intégrité des identifiants

Les identifiants MongoDB doivent être uniques au sein de leur collection.

MongoDB garantit l'unicité du champ `_id`.

Les identifiants métier utilisés pour `Agency` et `Tool` doivent également respecter les conventions définies dans leurs
sections respectives.

Aucune contrainte d'unicité supplémentaire sur les autres champs, notamment l'adresse e-mail du collaborateur, n'est
définie dans cette conception à ce stade.

### 6.7 Exécution des validations

La définition des annotations Jakarta Validation dans les modèles ne garantit pas leur exécution automatique lors de
chaque opération de persistance avec Spring Data MongoDB.

La couche applicative doit déclencher les validations nécessaires avant les opérations de création ou de mise à jour.

Les vérifications de références entre collections doivent également être réalisées explicitement lorsque les opérations
métier l'exigent.

Les tests unitaires et d'intégration doivent couvrir les règles de validation et les cas d'erreur associés.

### 6.8 Points restant à préciser

Les éléments suivants nécessitent encore une définition ou une vérification :

- Les champs obligatoires et les règles de validation de `AuditLog`.
- Les contraintes de longueur éventuelles sur les champs texte.
- Les règles de validation du format des URL.
- La correspondance entre `Collaborator.agencyCode` et `Agency._id`.
- Les règles d'unicité supplémentaires éventuellement nécessaires.

Les règles présentées dans cette section devront être ajustées si les besoins métier ou l'implémentation évoluent.

## 7. Indexation MongoDB

### 7.1 Objectif

Les index MongoDB permettent d'améliorer les performances des opérations de recherche, de filtrage, de tri et de
consultation des documents.

Ils doivent être définis en fonction des requêtes réellement utilisées par l'application et des besoins fonctionnels
identifiés.

L'objectif est de conserver une indexation adaptée à la nouvelle architecture, sans multiplier inutilement les index.

### 7.2 Principes d'indexation

La stratégie d'indexation repose sur les principes suivants :

- Chaque document possède un identifiant MongoDB `_id`, indexé automatiquement par MongoDB.
- Les champs utilisés fréquemment dans les critères de recherche peuvent nécessiter des index supplémentaires.
- Les champs utilisés pour filtrer ou trier les résultats doivent être évalués en fonction des requêtes applicatives.
- Les index composés peuvent être utilisés lorsque plusieurs champs sont régulièrement employés ensemble dans une même
  requête.
- Les index inutiles doivent être évités, car ils augmentent le coût des opérations d'écriture et l'espace de stockage
  nécessaire.

### 7.3 Collections concernées

Les cinq collections de la base ECA peuvent nécessiter des index complémentaires selon les opérations réalisées par le
backend.

| Collection      | Champs à examiner                                  | Besoins concernés                                                                |
|-----------------|----------------------------------------------------|----------------------------------------------------------------------------------|
| `collaborators` | `agencyCode`, `email`, `tags.type`, `tags.value`   | Recherche et filtrage des collaborateurs                                         |
| `agencies`      | `_id`, `name`, `address.city`                      | Identification et consultation des agences                                       |
| `tools`         | `_id`, `name`                                      | Consultation et recherche dans le catalogue officiel                             |
| `notifications` | `collaboratorId`, `read`, `createdAt`              | Consultation des notifications d'un collaborateur et filtrage par statut ou date |
| `audit_logs`    | `entityType`, `entityId`, `changedBy`, `changedAt` | Consultation et filtrage des journaux d'audit                                    |

Cette liste identifie les champs à examiner. Elle ne constitue pas une déclaration des index effectivement créés.

### 7.4 Index liés aux collaborateurs

La collection `collaborators` constitue le principal point d'attention pour l'indexation, car elle supporte les
fonctionnalités de recherche dans l'annuaire.

Les besoins à examiner comprennent notamment :

- Le filtrage des collaborateurs par agence.
- La recherche par compétence ou autre type de tag.
- La combinaison de plusieurs critères de recherche.
- La recherche éventuelle par adresse e-mail.

Les index sur les tableaux embarqués, notamment `tags`, doivent être évalués selon la structure réelle des requêtes
MongoDB.

### 7.5 Index liés aux notifications

La collection `notifications` doit permettre de retrouver efficacement les notifications d'un collaborateur.

Les critères à examiner comprennent :

- L'identifiant du collaborateur destinataire (`collaboratorId`).
- Le statut de lecture (`read`).
- La date de création (`createdAt`).

Un index composé pourra être envisagé si les requêtes utilisent régulièrement plusieurs de ces champs ensemble.

### 7.6 Index liés à la journalisation

La collection `audit_logs` pourra nécessiter des index permettant de retrouver les événements selon :

- Le type d'entité concernée (`entityType`).
- L'identifiant de l'entité (`entityId`).
- L'auteur de la modification (`changedBy`).
- La date de modification (`changedAt`).

La sélection définitive des index dépendra des besoins de consultation et des règles de journalisation retenues.

### 7.7 Gestion des index avec Liquibase

Les index de la base ECA sont gérés à travers les scripts d'initialisation Liquibase.

Leur définition doit rester cohérente avec :

- Les collections réellement présentes.
- Les noms et types des champs des modèles Java.
- Les critères de recherche utilisés par le backend.
- Les conventions de nommage retenues pour les index.

Les scripts Liquibase constituent la référence pour connaître les index déclarés dans le projet.

### 7.8 Vérification et évolution

Les index doivent être vérifiés après leur création afin de confirmer leur présence et leur définition dans MongoDB.

Leur pertinence doit également être réévaluée lorsque les fonctionnalités de recherche et les requêtes de l'API
évoluent.

Les vérifications peuvent notamment porter sur :

- La présence des index attendus dans chaque collection.
- La cohérence entre les scripts Liquibase et les index réellement présents.
- L'utilisation des index par les requêtes applicatives.
- L'absence d'index redondants ou devenus inutiles.

La stratégie d'indexation pourra évoluer en fonction des observations réalisées lors des tests et de l'utilisation de
l'application.

La liste détaillée des index et leur définition technique sont documentées dans
`../implementation/initialisation-bdd.md`.

## 8. Points restant à confirmer

Certains éléments de la conception doivent encore être confirmés avec les interlocuteurs métier ou techniques d'Alltech.

Ils ne doivent pas être considérés comme des règles définitives tant que les décisions correspondantes n'ont pas été
validées.

### 8.1 Collaborateurs et tags

- **Vocabulaire des tags :** confirmer les types de tags autorisés (`profession`, `competence`, `client`, `mission`,
  `expertise`, `solicitable`, etc.).
- **Valeurs des tags :** déterminer si les valeurs sont entièrement libres ou si certaines doivent respecter un
  référentiel métier.
- **Recherche :** préciser les règles de recherche et de filtrage dans les tags.
- **Alimentation des profils :** confirmer quelles informations proviennent de l'Active Directory et lesquelles sont
  renseignées par les collaborateurs.

### 8.2 Agences

- **Correspondance des agences :** confirmer la relation entre `Collaborator.agencyCode` et l'identifiant `_id` de la
  collection `agencies`.
- **Identifiant des agences :** confirmer que le nom de la ville en majuscules constitue un identifiant suffisamment
  stable.
- **Agences d'une même ville :** déterminer si plusieurs agences peuvent exister dans une même ville.
- **Géolocalisation :** confirmer si les coordonnées géographiques sont nécessaires pour toutes les agences ou restent
  facultatives.

### 8.3 Outils

- **Catalogue officiel :** préciser les modalités de gestion et de mise à jour du catalogue par les ressources humaines.
- **Préférences individuelles :** préciser les règles de visibilité et d'ordre d'affichage des outils pour chaque
  collaborateur.
- **Outils personnels :** confirmer les éventuelles règles de validation et de présentation des outils ajoutés
  individuellement.

### 8.4 Notifications

- **Déclencheurs :** identifier les événements métier qui doivent générer une notification.
- **Destinataires :** confirmer si les notifications sont exclusivement individuelles ou si des notifications
  collectives sont également nécessaires.
- **Cycle de vie :** définir les règles de conservation et de suppression des notifications.
- **Consultation :** préciser les besoins de filtrage et de tri des notifications.

### 8.5 Journalisation — AuditLog

- **Événements suivis :** identifier les opérations qui doivent être journalisées.
- **Champs obligatoires :** définir les informations minimales à conserver pour chaque événement.
- **Valeurs modifiées :** confirmer si `oldValue` et `newValue` doivent rester des chaînes de caractères ou accepter des
  structures plus complexes.
- **Conservation :** définir les règles de rétention des journaux.
- **Auteur :** préciser comment identifier l'utilisateur à l'origine d'une modification.

### 8.6 Contraintes et indexation

Les points techniques suivants restent à vérifier ou à préciser :

- Les longueurs maximales autorisées pour les champs textuels.
- Les règles de validation des URL.
- Les éventuelles contraintes d'unicité supplémentaires, notamment sur les adresses e-mail.
- Les index réellement nécessaires au regard des requêtes du backend.
- La cohérence entre les index déclarés dans Liquibase et ceux présents dans MongoDB.
- La validation effective des objets embarqués lors des opérations de persistance.

### 8.7 Évolution et migration des données

La nouvelle conception étant différente de l'ancienne modélisation de la base de données, les modalités de migration
devront être définies si des données existantes doivent être conservées.

Les points à examiner sont notamment :

- La récupération des données des anciennes collections.
- La transformation des anciennes relations en tags embarqués.
- La correspondance entre les anciens identifiants et les nouveaux identifiants.
- La gestion des données incomplètes ou incohérentes.
- La stratégie de sauvegarde et de retour arrière.

### 8.8 Suivi des décisions

Les réponses obtenues devront être reportées dans cette documentation et, si nécessaire, dans les modèles Java et les
scripts Liquibase correspondants.

Toute modification de la structure des collections devra être répercutée dans les documents techniques concernés afin de
conserver une documentation cohérente avec l'implémentation.

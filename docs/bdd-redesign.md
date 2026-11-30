## 1. Modèle Agency

### Objectif

Le modèle `Agency` représente une agence Alltech.

La collection `agencies` reste indépendante afin de permettre sa réutilisation éventuelle par d'autres applications,
notamment pour la gestion des bureaux et des salles de réunion.

### Choix de conception

- Une agence possède un identifiant métier (`_id`) basé sur le nom de sa ville, en majuscules (ex. : `NIORT`, `NANTES`,
  `BORDEAUX`).
- Aucun champ `code` supplémentaire n'est nécessaire.
- Aucun numéro ou nom de département n'est utilisé comme identifiant.
- Aucun champ `country` n'est conservé.
- L'adresse est obligatoire et intégrée directement au document.
- Les coordonnées GPS sont facultatives et intégrées directement au document.

### Structure du document

Collection : `agencies`

| Champ      | Type          | Obligatoire | Description                                       |
|------------|---------------|-------------|---------------------------------------------------|
| `_id`      | String        | Oui         | Identifiant métier de l'agence, basé sur la ville |
| `name`     | String        | Oui         | Nom de l'agence                                   |
| `address`  | AgencyAddress | Oui         | Adresse postale de l'agence                       |
| `location` | GeoLocation   | Non         | Coordonnées GPS de l'agence                       |

#### AgencyAddress

Objet embarqué dans `Agency`.

| Champ           | Type   | Obligatoire | Description     |
|-----------------|--------|-------------|-----------------|
| `streetAddress` | String | Oui         | Adresse postale |
| `postalCode`    | String | Oui         | Code postal     |
| `city`          | String | Oui         | Ville           |

#### GeoLocation

Objet embarqué dans `Agency`.

| Champ       | Type   | Obligatoire            | Description                           |
|-------------|--------|------------------------|---------------------------------------|
| `latitude`  | Double | Oui si location existe | Latitude, comprise entre -90 et 90    |
| `longitude` | Double | Oui si location existe | Longitude, comprise entre -180 et 180 |

### Validation

Les contraintes Jakarta Validation suivantes sont appliquées :

- `Agency.name` : `@NotBlank`
- `Agency.address` : `@NotNull` et `@Valid`
- `Agency.location` : `@Valid`, sans `@NotNull`
- `AgencyAddress.streetAddress` : `@NotBlank`
- `AgencyAddress.postalCode` : `@NotBlank`
- `AgencyAddress.city` : `@NotBlank`
- `GeoLocation.latitude` : `@NotNull`, `@DecimalMin("-90.0")`, `@DecimalMax("90.0")`
- `GeoLocation.longitude` : `@NotNull`, `@DecimalMin("-180.0")`, `@DecimalMax("180.0")`

Les coordonnées sont donc facultatives au niveau de l'agence, mais les deux valeurs sont obligatoires lorsque l'objet
`location` est renseigné.

### Persistance

- Repository : `AgencyRepository`
- Collection MongoDB : `agencies`
- Identifiant MongoDB : `String`
- Les opérations CRUD standard sont fournies par `MongoRepository`.

## 2. Modèle Tool

### Objectif

Le modèle `Tool` représente un outil officiel mis à disposition des collaborateurs Alltech.

Les outils officiels sont gérés centralement par les ressources humaines (RH) et stockés dans une collection
indépendante.

### Choix de conception

- Une collection `tools` regroupe les outils officiels.
- Chaque outil possède un identifiant métier significatif, écrit en majuscules (ex. : `TEAMS`, `MOOCIT`, `ELEVO`).
- Aucun identifiant technique supplémentaire n'est nécessaire.
- Aucune catégorie ni collection de catégories n'est conservée.
- Aucun champ `active` n'est nécessaire.
- Un outil officiel peut être directement supprimé du catalogue.
- Les outils personnels ajoutés par les collaborateurs ne font pas partie de cette collection. Leur gestion sera définie
  lors de la conception du modèle `Collaborator`.
- Les informations propres à l'affichage par collaborateur, notamment la visibilité et la position, ne sont pas stockées
  dans ce modèle.

### Structure du document

Collection : `tools`

| Champ         | Type   | Obligatoire | Description                          |
|---------------|--------|-------------|--------------------------------------|
| `_id`         | String | Oui         | Identifiant métier unique de l'outil |
| `name`        | String | Oui         | Nom officiel de l'outil              |
| `description` | String | Non         | Description de l'outil               |
| `url`         | String | Oui         | URL d'accès à l'outil                |

L'identifiant métier est utilisé directement comme identifiant MongoDB (`_id`).

### Validation

Les contraintes Jakarta Validation suivantes sont appliquées :

- `Tool.id` : `@NotBlank`
- `Tool.name` : `@NotBlank`
- `Tool.description` : facultatif, aucune contrainte spécifique.
- `Tool.url` : `@NotBlank`

Les identifiants suivent la convention de nommage en majuscules. Cette convention est appliquée lors de la définition
des identifiants, sans contrainte de validation spécifique dans le modèle.

Aucune validation supplémentaire du format de l'URL n'est actuellement implémentée.

### Persistance

- Repository : `ToolRepository`
- Collection MongoDB : `tools`
- Identifiant MongoDB : `String`
- Les opérations CRUD standard sont fournies par `MongoRepository`.
- La suppression directe d'un outil est possible via son identifiant.

### Tests réalisés

Les tests du repository et du modèle couvrent les cas suivants :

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

### Travaux différés

Les éléments suivants seront traités lors de la phase globale de refonte de la base de données :

- Script Liquibase de création de la collection.
- Données initiales (seeds) du catalogue officiel.
- Index MongoDB, si nécessaires.
- Vérification de la cohérence entre les scripts, les modèles et la documentation.

## Modèle Notification

### Objectif et périmètre

La collection `notifications` stocke les notifications individuelles destinées aux collaborateurs.

Pour la V1 :

- Une notification est destinée à un seul collaborateur.
- Un collaborateur peut recevoir plusieurs notifications.
- Les notifications sont stockées indépendamment des documents Collaborator.
- Les notifications globales à l'application sont hors périmètre de la V1 et reportées à la V2.
- Aucune suppression automatique liée à une durée de conservation n'est prévue.

### Structure du modèle

Collection MongoDB : `notifications`

| Champ            | Type Java | Obligatoire | Description                               |
|------------------|-----------|-------------|-------------------------------------------|
| `id`             | String    | Oui         | Identifiant lisible de la notification    |
| `collaboratorId` | String    | Oui         | Identifiant du collaborateur destinataire |
| `type`           | String    | Oui         | Catégorie de notification                 |
| `message`        | String    | Oui         | Contenu de la notification                |
| `read`           | boolean   | Oui         | Indique si la notification a été lue      |
| `createdAt`      | Instant   | Oui         | Date et heure de création                 |

Le champ `read` est initialisé à `false` lors de la création d'une notification.

Le champ `createdAt` est automatiquement initialisé lors de la création de l'objet Notification.

L'identifiant est une chaîne de caractères lisible, conformément à la convention retenue pour les modèles de la nouvelle
architecture.

### Règles de validation

| Champ            | Validation        | Règle                               |
|------------------|-------------------|-------------------------------------|
| `id`             | `@NotBlank`       | L'identifiant ne peut pas être vide |
| `collaboratorId` | `@NotBlank`       | Le destinataire doit être renseigné |
| `type`           | `@NotBlank`       | Le type doit être renseigné         |
| `message`        | `@NotBlank`       | Le message doit être renseigné      |
| `read`           | Aucune contrainte | Valeur initiale `false`             |
| `createdAt`      | `@NotNull`        | La date de création est obligatoire |

Aucune contrainte supplémentaire n'est définie pour le moment concernant les valeurs possibles de `type`, la longueur du
message ou la durée de conservation des notifications.

### Repository et tests

Le repository `NotificationRepository` étend `MongoRepository<Notification, String>`.

Il utilise les opérations CRUD standard fournies par Spring Data MongoDB, sans méthode de recherche personnalisée pour
le moment.

Les tests d'intégration vérifient :

- L'enregistrement et la récupération d'une notification.
- L'enregistrement et la récupération de plusieurs notifications.
- La modification du statut de lecture.
- La suppression d'une notification par son identifiant.
- La vérification de l'existence d'une notification.

Les tests de validation du modèle vérifient également les champs obligatoires, la valeur initiale de `read` et
l'initialisation automatique de `createdAt`.

**Statut : modèle, repository et tests implémentés. Tous les tests passent.**

## 4. Modèle Collaborator

### Objectif et périmètre

Le modèle `Collaborator` représente un collaborateur Alltech et constitue le document central de l'espace collaboratif
ECA.

Chaque collaborateur est identifié directement par son identifiant Active Directory (AD), utilisé comme identifiant
MongoDB.

Le document regroupe les informations personnelles et les préférences propres au collaborateur afin de limiter les
relations entre collections et de conserver une structure largement autonome.

Les collaborateurs sont visibles dans l'annuaire dès la création de leur compte, même lorsque leur onboarding n'est pas
terminé.

Les rôles et habilitations restent gérés en dehors d'ECA, via Active Directory / Keycloak.

### Choix de conception

- L'identifiant Active Directory est utilisé directement comme identifiant MongoDB (`_id`).
- Aucun identifiant ECA supplémentaire n'est créé.
- L'agence est référencée par son code métier (`agencyCode`), et non par un identifiant technique.
- Les professions, compétences, expertises, clients et missions sont représentés par un système unifié de tags.
- Les tags sont embarqués dans le document Collaborator.
- Les préférences d'affichage des outils officiels sont stockées dans le document Collaborator.
- Les outils personnels sont également embarqués dans le document Collaborator.
- Les informations relatives aux outils officiels restent dans la collection indépendante `tools`.
- Les notifications restent dans la collection indépendante `notifications`.
- Les rôles ne sont pas stockés dans Collaborator : leur gestion reste externe à ECA.
- Le champ `onboardingCompleted` permet de connaître l'état d'avancement de l'onboarding, sans conditionner la
  visibilité du collaborateur dans l'annuaire.

### Structure du document

Collection MongoDB : `collaborators`

| Champ                 | Type                 | Obligatoire | Description                                    |
|-----------------------|----------------------|-------------|------------------------------------------------|
| `_id`                 | String               | Oui         | Identifiant Active Directory du collaborateur  |
| `firstName`           | String               | Oui         | Prénom du collaborateur                        |
| `lastName`            | String               | Oui         | Nom du collaborateur                           |
| `email`               | String               | Oui         | Adresse e-mail professionnelle                 |
| `agencyCode`          | String               | Oui         | Code métier de l'agence de rattachement        |
| `presentation`        | String               | Non         | Présentation personnelle du collaborateur      |
| `photoUrl`            | String               | Non         | URL de la photo du collaborateur               |
| `onboardingCompleted` | boolean              | Oui         | Indique si l'onboarding est terminé            |
| `tags`                | List<Tag>            | Oui         | Tags associés au collaborateur                 |
| `toolPreferences`     | List<ToolPreference> | Oui         | Préférences d'affichage des outils officiels   |
| `personalTools`       | List<PersonalTool>   | Oui         | Outils personnels ajoutés par le collaborateur |

Les listes `tags`, `toolPreferences` et `personalTools` sont initialisées avec des listes vides.

Le champ `onboardingCompleted` est initialisé à `false`.

#### Tag

Objet embarqué dans `Collaborator`.

| Champ   | Type   | Obligatoire | Description                            |
|---------|--------|-------------|----------------------------------------|
| `type`  | String | Oui         | Type de tag (ex. : competence, client) |
| `value` | String | Oui         | Valeur du tag (ex. : Java, Massif)     |

La structure repose volontairement sur deux champs. Le vocabulaire des types de tags pourra être précisé ultérieurement
selon les besoins métier.

#### ToolPreference

Objet embarqué dans `Collaborator`.

| Champ      | Type    | Obligatoire | Description                                  |
|------------|---------|-------------|----------------------------------------------|
| `toolId`   | String  | Oui         | Identifiant de l'outil officiel dans `tools` |
| `visible`  | boolean | Oui         | Indique si l'outil doit être affiché         |
| `position` | int     | Oui         | Position d'affichage de l'outil              |

Par défaut, `visible` vaut `true` et `position` vaut `0`.

Le champ `toolId` permet de retrouver les informations officielles de l'outil dans la collection `tools`. Aucune
information descriptive de l'outil n'est dupliquée dans les préférences.

#### PersonalTool

Objet embarqué dans `Collaborator`.

| Champ         | Type   | Obligatoire | Description              |
|---------------|--------|-------------|--------------------------|
| `name`        | String | Oui         | Nom de l'outil personnel |
| `description` | String | Non         | Description de l'outil   |
| `url`         | String | Oui         | URL d'accès à l'outil    |

Les outils personnels sont stockés directement dans le document Collaborator et ne font pas partie du catalogue officiel
`tools`.

### Validation

Les contraintes Jakarta Validation suivantes sont appliquées :

**Collaborator**

- `adIdentifier` : `@NotBlank`
- `firstName` : `@NotBlank`
- `lastName` : `@NotBlank`
- `email` : `@NotBlank` et `@Email`
- `agencyCode` : `@NotBlank`
- `presentation` : facultatif, aucune contrainte spécifique.
- `photoUrl` : facultatif, aucune contrainte spécifique.
- `onboardingCompleted` : valeur initiale `false`.
- `tags`, `toolPreferences` et `personalTools` : listes initialisées vides et validation en cascade avec `@Valid`.

**Tag**

- `type` : `@NotBlank`
- `value` : `@NotBlank`

**ToolPreference**

- `toolId` : `@NotBlank`
- `visible` : valeur initiale `true`.
- `position` : `@Min(0)`, valeur initiale `0`.

**PersonalTool**

- `name` : `@NotBlank`
- `description` : facultatif, aucune contrainte spécifique.
- `url` : `@NotBlank`

Aucune longueur maximale n'est définie pour les champs texte.

Aucune validation spécifique du format des URL n'est actuellement implémentée.

La cohérence de `agencyCode` avec la collection `agencies` relève de la logique applicative. Aucune clé étrangère
MongoDB n'est utilisée.

### Persistance

- Repository : `CollaboratorRepository`
- Collection MongoDB : `collaborators`
- Identifiant MongoDB : `String` (identifiant Active Directory)
- Les opérations CRUD standard sont fournies par `MongoRepository`.
- Aucune méthode de recherche personnalisée n'est actuellement définie.

### Tests réalisés

Les tests du modèle et des objets embarqués couvrent les cas suivants :

**CollaboratorTest**

- Initialisation avec le constructeur.
- Valeurs par défaut.
- Validation d'un collaborateur correctement renseigné.
- Rejet des champs obligatoires manquants ou vides.
- Rejet d'une adresse e-mail invalide.
- Acceptation des champs facultatifs non renseignés.
- Réinitialisation des listes à des listes vides lorsqu'elles sont nulles.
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

**CollaboratorRepositoryTest**

- Enregistrement et récupération d'un collaborateur.
- Recherche d'un collaborateur inexistant.
- Modification d'un document existant.
- Suppression par identifiant.
- Vérification de l'existence d'un collaborateur.
- Persistance des structures embarquées (`tags`, `toolPreferences` et `personalTools`).

**Statut : modèle, objets embarqués, repository et tests implémentés. Tous les tests passent.**

### Travaux différés

Les éléments suivants seront traités lors de la phase globale de refonte de la base de données :

- Script Liquibase de création de la collection.
- Vérification des index MongoDB nécessaires, notamment pour les recherches dans l'annuaire.
- Définition du vocabulaire des types de tags et des règles métier associées.
- Définition du mécanisme de synchronisation des informations issues d'Active Directory.
- Clarification du fonctionnement de l'onboarding et des notifications associées.
- Vérification de la cohérence entre les scripts, les modèles et la documentation.


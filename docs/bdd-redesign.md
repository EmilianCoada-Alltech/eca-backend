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

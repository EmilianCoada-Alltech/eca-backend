# Référence API — ECA Backend

**Version :** 1.0  
**Date :** 02/12/2026  
**Statut :** En cours de développement

---

## 1. Présentation

Ce document décrit les endpoints HTTP exposés par le backend de l'application ECA (Espace Collaborateur Alltech).

Il constitue la référence fonctionnelle et technique des API disponibles pour les applications clientes.

Pour chaque endpoint, il précise :

- La méthode HTTP et le chemin d'accès.
- La description de son objectif.
- Les paramètres éventuels.
- La structure des données retournées.
- Les codes de réponse HTTP identifiés.

Ce document sera enrichi au fur et à mesure du développement des endpoints.

## 2. Conventions générales

### 2.1 Préfixe et organisation des routes

Les endpoints de l'API utilisent le préfixe suivant :

`/api`

Les routes sont organisées directement par ressource ou domaine fonctionnel.

Exemples :

- `/api/agencies`
- `/api/tools`
- `/api/collaborators`
- `/api/notifications`

Cette organisation permet de conserver des routes simples et explicites, sans introduire de niveau intermédiaire dédié
aux données de référence.

### 2.2 Format des échanges

Les réponses de l'API sont retournées au format JSON.

Les DTO (*Data Transfer Objects*) définissent les structures de données exposées aux applications clientes. Les modèles
de persistance MongoDB ne sont pas directement exposés.

---

## 3. Agencies

Cette API permet de consulter les agences enregistrées dans la collection MongoDB `agencies`.

Chaque agence possède un identifiant métier correspondant à son identifiant MongoDB (`_id`), ainsi que son nom et son
adresse.

Les informations de localisation géographique sont facultatives.

**Périmètre actuel**

L'API propose actuellement deux opérations de consultation :

- Récupérer la liste des agences.
- Récupérer une agence à partir de son identifiant.

Les opérations de création, de modification et de suppression ne sont pas incluses dans le périmètre actuel. Leur
nécessité et leurs modalités de gestion restent à confirmer.

### 3.1 Récupérer toutes les agences

| Propriété             | Valeur                         |
|-----------------------|--------------------------------|
| Méthode HTTP          | `GET`                          |
| Endpoint              | `/api/agencies`                |
| Description           | Récupérer la liste des agences |
| Paramètres de chemin  | Aucun                          |
| Paramètres de requête | Aucun                          |
| Corps de la requête   | Aucun                          |
| Réponse nominale      | `200 OK`                       |

**Exemple de requête**

```http
GET /api/agencies
```

**Fonctionnement**

L'endpoint retourne l'ensemble des agences enregistrées dans la collection MongoDB `agencies`.

Aucun filtrage n'est appliqué.

Si aucune agence n'est enregistrée, l'API retourne une liste vide.

**Exemple de réponse**

```json
[
  {
    "id": "NIORT",
    "name": "Agence de Niort",
    "address": {
      "streetAddress": "10 rue Exemple",
      "postalCode": "79000",
      "city": "Niort"
    },
    "location": {
      "latitude": 46.3237,
      "longitude": -0.4648
    }
  },
  {
    "id": "NANTES",
    "name": "Agence de Nantes",
    "address": {
      "streetAddress": "5 rue Exemple",
      "postalCode": "44000",
      "city": "Nantes"
    },
    "location": null
  }
]
```

*Les données ci-dessus sont illustratives. La réponse réelle dépend des agences enregistrées en base.*

**Implémentation technique**

La récupération utilise les composants suivants :

- `AgencyRepository` pour accéder aux documents MongoDB.
- `AgencyService` pour gérer la récupération des agences.
- `AgencyController` pour exposer l'endpoint HTTP.
- `AgencyMapper` pour convertir les modèles en DTO.
- `AgencyResponse` pour définir la structure de réponse.

Le service utilise la méthode `findAll()` du `AgencyRepository`.

**Tests automatisés**

Le comportement est couvert par les tests suivants :

- `AgencyRepositoryTest`
- `AgencyServiceTest`
- `AgencyMapperTest`
- `AgencyControllerTest`

Les tests vérifient notamment la récupération des agences, le retour d'une liste vide et la conversion des modèles en
DTO.

### 3.2 Récupérer une agence par son identifiant

| Propriété             | Valeur                                           |
|-----------------------|--------------------------------------------------|
| Méthode HTTP          | `GET`                                            |
| Endpoint              | `/api/agencies/{id}`                             |
| Description           | Récupérer une agence à partir de son identifiant |
| Paramètre de chemin   | `id` : identifiant de l'agence                   |
| Paramètres de requête | Aucun                                            |
| Corps de la requête   | Aucun                                            |
| Réponse nominale      | `200 OK`                                         |

**Exemple de requête**

```http
GET /api/agencies/NIORT
```

**Fonctionnement**

L'endpoint recherche une agence dans la collection MongoDB `agencies` à partir de son identifiant.

L'identifiant correspond à la valeur du champ `_id` du document MongoDB. Il s'agit d'un identifiant métier, par exemple
`NIORT`, `NANTES` ou `BORDEAUX`.

Si une agence correspond à l'identifiant fourni, elle est retournée sous la forme d'un DTO `AgencyResponse`.

Si aucune agence ne correspond à l'identifiant fourni, l'API retourne une réponse `404 Not Found`.

**Exemple de réponse**

```json
{
  "id": "NIORT",
  "name": "Agence de Niort",
  "address": {
    "streetAddress": "10 rue Exemple",
    "postalCode": "79000",
    "city": "Niort"
  },
  "location": {
    "latitude": 46.3237,
    "longitude": -0.4648
  }
}
```

*Les données ci-dessus sont illustratives.*

**Codes de réponse**

| Code HTTP       | Signification                                       |
|-----------------|-----------------------------------------------------|
| `200 OK`        | Agence récupérée avec succès.                       |
| `404 Not Found` | Aucune agence ne correspond à l'identifiant fourni. |

**Implémentation technique**

La recherche utilise la méthode `findById()` du `AgencyRepository`.

Le `AgencyService` retourne un `Optional<Agency>` afin de représenter la présence ou l'absence de l'agence recherchée.

Le `AgencyController` convertit ce résultat en réponse HTTP :

- `200 OK` si l'agence existe.
- `404 Not Found` si aucune agence ne correspond à l'identifiant fourni.

Le `AgencyMapper` convertit le modèle en DTO de réponse.

**Tests automatisés**

Le comportement est couvert par :

- `AgencyRepositoryTest`
- `AgencyServiceTest`
- `AgencyMapperTest`
- `AgencyControllerTest`

Les tests vérifient notamment la récupération d'une agence existante et le retour d'une erreur `404 Not Found`
lorsqu'elle est introuvable.

### 3.3 DTO de réponse

L'API utilise des DTO afin de contrôler les données exposées aux applications clientes indépendamment de la structure
interne de persistance.

Aucun DTO de requête n'est nécessaire pour le périmètre actuel, puisque les endpoints sont uniquement des opérations de
consultation.

**DTO de réponse : `AgencyResponse`**

```java
public record AgencyResponse(
        String id,
        String name,
        AgencyAddressResponse address,
        GeoLocationResponse location
) {
}
```

| Champ      | Type                  | Description                              |
|------------|-----------------------|------------------------------------------|
| `id`       | String                | Identifiant métier de l'agence.          |
| `name`     | String                | Nom de l'agence.                         |
| `address`  | AgencyAddressResponse | Adresse de l'agence.                     |
| `location` | GeoLocationResponse   | Coordonnées géographiques, facultatives. |

**DTO : `AgencyAddressResponse`**

```java
public record AgencyAddressResponse(
        String streetAddress,
        String postalCode,
        String city
) {
}
```

| Champ           | Type   | Description                  |
|-----------------|--------|------------------------------|
| `streetAddress` | String | Adresse postale de l'agence. |
| `postalCode`    | String | Code postal de l'agence.     |
| `city`          | String | Ville de l'agence.           |

**DTO : `GeoLocationResponse`**

```java
public record GeoLocationResponse(
        Double latitude,
        Double longitude
) {
}
```

| Champ       | Type   | Description                         |
|-------------|--------|-------------------------------------|
| `latitude`  | Double | Latitude géographique de l'agence.  |
| `longitude` | Double | Longitude géographique de l'agence. |

La propriété `location` peut être nulle lorsqu'aucune localisation géographique n'est renseignée.

### 3.4 Implémentation technique et tests automatisés

**Architecture technique**

L'API Agencies suit une architecture en couches afin de séparer les responsabilités :

| Couche     | Classe                  | Responsabilité                                        |
|------------|-------------------------|-------------------------------------------------------|
| Controller | `AgencyController`      | Expose les endpoints HTTP et gère les réponses.       |
| Service    | `AgencyService`         | Contient la logique de consultation des agences.      |
| Repository | `AgencyRepository`      | Assure l'accès aux données MongoDB.                   |
| Mapper     | `AgencyMapper`          | Convertit les modèles en DTO de réponse.              |
| DTO        | `AgencyResponse`        | Définit la structure de réponse d'une agence.         |
| DTO        | `AgencyAddressResponse` | Définit la structure de l'adresse.                    |
| DTO        | `GeoLocationResponse`   | Définit la structure de la localisation géographique. |
| Modèle     | `Agency`                | Représente une agence dans MongoDB.                   |

**Collection MongoDB utilisée**

| Collection | Utilisation           |
|------------|-----------------------|
| `agencies` | Stockage des agences. |

**Tests automatisés**

Les tests sont répartis sur les couches suivantes :

| Couche     | Classe de test         | Vérifications                                                                      |
|------------|------------------------|------------------------------------------------------------------------------------|
| Repository | `AgencyRepositoryTest` | Persistance et récupération des agences.                                           |
| Service    | `AgencyServiceTest`    | Consultation, récupération par identifiant et gestion des ressources introuvables. |
| Mapper     | `AgencyMapperTest`     | Conversion des modèles Agency en DTO, avec ou sans localisation.                   |
| Controller | `AgencyControllerTest` | Endpoints HTTP, structures JSON, codes de réponse et gestion des erreurs.          |

**État actuel**

L'API Agencies est implémentée et ses tests automatisés sont validés.

La suite complète de tests du projet a été exécutée avec succès : **175 tests passés**.

---

## 4. Tools

Cette API permet de consulter le catalogue officiel des outils mis à disposition des collaborateurs.

Les outils sont enregistrés dans la collection MongoDB `tools`.

Chaque outil possède un identifiant métier, un nom, une description facultative et une URL permettant d'accéder à
l'outil.

**Périmètre actuel**

L'API propose actuellement deux opérations de consultation :

- Récupérer la liste des outils.
- Récupérer un outil à partir de son identifiant.

Les opérations de création, de modification et de suppression ne sont pas incluses dans le périmètre actuel. Les
modalités de gestion du catalogue restent à confirmer.

### 4.1 Récupérer tous les outils

| Propriété             | Valeur                        |
|-----------------------|-------------------------------|
| Méthode HTTP          | `GET`                         |
| Endpoint              | `/api/tools`                  |
| Description           | Récupérer la liste des outils |
| Paramètres de chemin  | Aucun                         |
| Paramètres de requête | Aucun                         |
| Corps de la requête   | Aucun                         |
| Réponse nominale      | `200 OK`                      |

**Exemple de requête**

```http
GET /api/tools
```

**Fonctionnement**

L'endpoint retourne l'ensemble des outils enregistrés dans la collection MongoDB `tools`.

Aucun filtrage n'est appliqué.

Si aucun outil n'est enregistré, l'API retourne une liste vide.

**Exemple de réponse**

```json
[
  {
    "id": "MOOCIT",
    "name": "MOOCit",
    "description": "Online learning platform",
    "url": "https://moocit.example.com"
  },
  {
    "id": "TEAMS",
    "name": "Microsoft Teams",
    "description": "Collaboration platform",
    "url": "https://teams.microsoft.com"
  }
]
```

*Les données ci-dessus sont illustratives. La réponse réelle dépend des outils enregistrés en base.*

**Implémentation technique**

La récupération utilise les composants suivants :

- `ToolRepository` pour accéder aux documents MongoDB.
- `ToolService` pour gérer la récupération des outils.
- `ToolController` pour exposer l'endpoint HTTP.
- `ToolMapper` pour convertir les modèles en DTO.
- `ToolResponse` pour définir la structure de réponse.

Le service utilise la méthode `findAll()` du `ToolRepository`.

**Tests automatisés**

Le comportement est couvert par :

- `ToolServiceTest`
- `ToolMapperTest`
- `ToolControllerTest`

Les tests vérifient notamment la récupération des outils, le retour d'une liste vide et la conversion des modèles en
DTO.

### 4.2 Récupérer un outil par son identifiant

| Propriété             | Valeur                                         |
|-----------------------|------------------------------------------------|
| Méthode HTTP          | `GET`                                          |
| Endpoint              | `/api/tools/{id}`                              |
| Description           | Récupérer un outil à partir de son identifiant |
| Paramètre de chemin   | `id` : identifiant de l'outil                  |
| Paramètres de requête | Aucun                                          |
| Corps de la requête   | Aucun                                          |
| Réponse nominale      | `200 OK`                                       |

**Exemple de requête**

```http
GET /api/tools/MOOCIT
```

**Fonctionnement**

L'endpoint recherche un outil dans la collection MongoDB `tools` à partir de son identifiant.

L'identifiant correspond à la valeur du champ `_id` du document MongoDB. Il s'agit d'un identifiant métier, par exemple
`MOOCIT`, `ELEVO` ou `TEAMS`.

Si un outil correspond à l'identifiant fourni, il est retourné sous la forme d'un DTO `ToolResponse`.

Si aucun outil ne correspond à l'identifiant fourni, l'API retourne une réponse `404 Not Found`.

**Exemple de réponse**

```json
{
  "id": "MOOCIT",
  "name": "MOOCit",
  "description": "Online learning platform",
  "url": "https://moocit.example.com"
}
```

*Les données ci-dessus sont illustratives.*

**Codes de réponse**

| Code HTTP       | Signification                                     |
|-----------------|---------------------------------------------------|
| `200 OK`        | Outil récupéré avec succès.                       |
| `404 Not Found` | Aucun outil ne correspond à l'identifiant fourni. |

**Implémentation technique**

La recherche utilise la méthode `findById()` du `ToolRepository`.

Le `ToolService` retourne un `Optional<Tool>` afin de représenter la présence ou l'absence de l'outil recherché.

Le `ToolController` convertit ce résultat en réponse HTTP :

- `200 OK` si l'outil existe.
- `404 Not Found` si aucun outil ne correspond à l'identifiant fourni.

Le `ToolMapper` convertit le modèle en DTO de réponse.

**Tests automatisés**

Le comportement est couvert par :

- `ToolServiceTest`
- `ToolMapperTest`
- `ToolControllerTest`

Les tests vérifient notamment la récupération d'un outil existant et le retour d'une erreur `404 Not Found` lorsqu'il
est introuvable.

### 4.3 DTO de réponse

L'API utilise un DTO afin de contrôler les données exposées aux applications clientes indépendamment de la structure
interne de persistance.

Aucun DTO de requête n'est nécessaire pour le périmètre actuel, puisque les endpoints sont uniquement des opérations de
consultation.

**DTO de réponse : `ToolResponse`**

```java
public record ToolResponse(
        String id,
        String name,
        String description,
        String url
) {
}
```

| Champ         | Type   | Description                         |
|---------------|--------|-------------------------------------|
| `id`          | String | Identifiant métier de l'outil.      |
| `name`        | String | Nom de l'outil.                     |
| `description` | String | Description facultative de l'outil. |
| `url`         | String | URL permettant d'accéder à l'outil. |

La propriété `description` peut être nulle lorsqu'aucune description n'est renseignée.

### 4.4 Implémentation technique et tests automatisés

**Architecture technique**

L'API Tools suit une architecture en couches afin de séparer les responsabilités :

| Couche     | Classe           | Responsabilité                                  |
|------------|------------------|-------------------------------------------------|
| Controller | `ToolController` | Expose les endpoints HTTP et gère les réponses. |
| Service    | `ToolService`    | Contient la logique de consultation des outils. |
| Repository | `ToolRepository` | Assure l'accès aux données MongoDB.             |
| Mapper     | `ToolMapper`     | Convertit les modèles en DTO de réponse.        |
| DTO        | `ToolResponse`   | Définit la structure de réponse d'un outil.     |
| Modèle     | `Tool`           | Représente un outil dans MongoDB.               |

**Collection MongoDB utilisée**

| Collection | Utilisation                                |
|------------|--------------------------------------------|
| `tools`    | Stockage du catalogue officiel des outils. |

**Tests automatisés**

Les tests sont répartis sur les couches suivantes :

| Couche     | Classe de test       | Vérifications                                                                      |
|------------|----------------------|------------------------------------------------------------------------------------|
| Service    | `ToolServiceTest`    | Consultation, récupération par identifiant et gestion des ressources introuvables. |
| Mapper     | `ToolMapperTest`     | Conversion des modèles Tool en DTO, y compris avec une description nulle.          |
| Controller | `ToolControllerTest` | Endpoints HTTP, structures JSON, codes de réponse et gestion des erreurs.          |

**État actuel**

L'API Tools est implémentée et ses tests automatisés sont validés.

La suite complète de tests du projet a été exécutée avec succès : **175 tests passés**.

## 5. Collaborators

Cette API permet de consulter les profils des collaborateurs enregistrés dans la collection MongoDB `collaborators`.

Elle distingue deux types de consultation :

- Récupérer son propre profil à partir de l'identité du collaborateur authentifié.
- Récupérer le profil d'un autre collaborateur à partir de son identifiant.

Les données retournées peuvent varier selon le contexte de consultation, notamment concernant les informations
personnelles et les outils affichés.

### 5.1 Récupérer son propre profil

| Propriété             | Valeur                                           |
|-----------------------|--------------------------------------------------|
| Méthode HTTP          | `GET`                                            |
| Endpoint              | `/api/collaborators/me`                          |
| Description           | Récupérer le profil du collaborateur authentifié |
| Paramètres de chemin  | Aucun                                            |
| Paramètres de requête | Aucun                                            |
| Corps de la requête   | Aucun                                            |
| Authentification      | Requise                                          |
| Réponse nominale      | `200 OK`                                         |

**Exemple de requête**

```http
GET /api/collaborators/me
```

**Fonctionnement**

L'endpoint récupère le profil du collaborateur actuellement authentifié.

L'identifiant AD du collaborateur est extrait du contexte d'authentification à partir de `Principal.getName()`.

Cet identifiant est utilisé pour rechercher le document correspondant dans la collection MongoDB `collaborators`.

Le profil retourné contient les informations suivantes :

- Les informations personnelles et professionnelles enregistrées dans le profil.
- L'état d'avancement de l'onboarding (`onboardingCompleted`).
- Les tags associés au collaborateur.
- La liste fusionnée des outils officiels et personnels, y compris ceux qui sont masqués.

**Gestion des outils**

La liste des outils retournée combine deux sources :

- Le catalogue officiel enregistré dans la collection `tools`.
- Les outils personnels enregistrés directement dans le document du collaborateur.

Pour les outils officiels, les préférences du collaborateur déterminent leur visibilité et leur position.

Lorsqu'aucune préférence n'est enregistrée pour un outil officiel, les valeurs par défaut sont :

- `visible = true`
- `position = 0`

Les préférences associées à des outils qui ne figurent plus dans le catalogue officiel ne sont pas retournées.

Les outils personnels sont retournés avec leurs propres propriétés, notamment leur visibilité et leur position.

**Exemple de réponse**

```json
{
  "adIdentifier": "user123",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@alltech.fr",
  "agencyCode": "NIORT",
  "presentation": "Présentation du collaborateur.",
  "photoUrl": "https://example.com/photo.jpg",
  "onboardingCompleted": true,
  "tags": [
    {
      "type": "EXPERTISE",
      "value": "Java"
    }
  ],
  "tools": [
    {
      "type": "OFFICIAL",
      "toolId": "TEAMS",
      "name": "Microsoft Teams",
      "description": "Collaboration platform",
      "url": "https://teams.microsoft.com",
      "visible": true,
      "position": 1
    },
    {
      "type": "PERSONAL",
      "toolId": "8f4a2c91-6d3e-4b75-9a12-1c8e5f7d203a",
      "name": "My personal tool",
      "description": "Personal description",
      "url": "https://example.com",
      "visible": false,
      "position": 2
    }
  ]
}
```

*Les données ci-dessus sont illustratives. La réponse réelle dépend des informations enregistrées pour le collaborateur
et du catalogue officiel des outils.*

**Codes de réponse**

| Code HTTP       | Signification                                                  |
|-----------------|----------------------------------------------------------------|
| `200 OK`        | Profil du collaborateur récupéré avec succès.                  |
| `404 Not Found` | Aucun collaborateur ne correspond à l'identifiant authentifié. |

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour récupérer et construire les données du profil.
- `CollaboratorRepository` pour accéder aux documents MongoDB.
- `ToolRepository` pour récupérer le catalogue officiel des outils.
- `CollaboratorMapper` pour convertir le modèle en `DTO`.
- `CollaboratorPersonalProfileResponse` pour définir la structure du profil retourné.
- `CollaboratorToolResponse` pour représenter les outils.
- `TagResponse` pour représenter les tags.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur et `findAll()` du
`ToolRepository` pour récupérer le catalogue officiel.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorMapperTest`
- `CollaboratorControllerTest`

Les tests vérifient notamment :

- La récupération du profil du collaborateur.
- La gestion d'un collaborateur introuvable.
- L'application des préférences de visibilité et de position des outils officiels.
- L'intégration des outils personnels.
- L'ignorance des préférences associées aux outils absents du catalogue.
- La conversion du profil en DTO.
- La récupération du profil à partir de l'identité authentifiée.

**État actuel**

L'endpoint `GET /api/collaborators/me` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Requête réelle vérifiée avec succès dans Postman.
- Vérification du profil personnel et de la liste fusionnée des outils officiels et personnels, triés par position.

L'intégration avec le mécanisme d'authentification externe reste à confirmer. L'implémentation suppose que
`Principal.getName()` retourne l'identifiant AD du collaborateur.

### 5.2 Récupérer le profil d'un collaborateur

| Propriété                        | Valeur                                                   |
|----------------------------------|----------------------------------------------------------|
| Méthode HTTP                     | `GET`                                                    |
| Endpoint                         | `/api/collaborators/{id}`                                |
| Description                      | Récupérer le profil consultable d'un autre collaborateur |
| Paramètre de chemin              | `id` : identifiant AD du collaborateur                   |
| Paramètres de requête            | Aucun                                                    |
| Corps de la requête              | Aucun                                                    |
| Réponse nominale                 | `200 OK`                                                 |
| Authentification et autorisation | À confirmer                                              |

**Exemple de requête**

```http
GET /api/collaborators/user456
```

**Fonctionnement**

L'endpoint permet de récupérer le profil d'un collaborateur à partir de son identifiant AD.

L'identifiant fourni est utilisé pour rechercher le document correspondant dans la collection MongoDB `collaborators`.

Le profil retourné contient les informations suivantes :

- L'identifiant AD du collaborateur (`adIdentifier`).
- Son prénom et son nom.
- Son agence (`agencyCode`).
- Sa présentation (`presentation`).
- L'URL de sa photo (`photoUrl`).
- Les tags associés à son profil.
- Les outils officiels et personnels dont la visibilité est activée.

Contrairement à la consultation de son propre profil (`GET /api/collaborators/me`), cette réponse n'expose pas l'adresse
e-mail ni l'état d'avancement de l'onboarding (`onboardingCompleted`).

**Gestion des outils**

La liste des outils retournée combine deux sources :

- Le catalogue officiel enregistré dans la collection `tools`.
- Les outils personnels enregistrés dans le document du collaborateur.

Seuls les outils dont la propriété `visible` est égale à `true` sont retournés.

Pour les outils officiels :

- Une préférence existante détermine leur visibilité et leur position.
- En l'absence de préférence, l'outil est considéré comme visible (`visible = true`) avec une position par défaut de
  `0`.
- Les préférences associées à des outils absents du catalogue officiel sont ignorées.

Pour les outils personnels, les propriétés enregistrées dans le document du collaborateur déterminent leur visibilité et
leur position.

Les outils sont retournés avec leur nom, leur description, leur URL et les informations nécessaires à leur
identification.

**Exemple de réponse**

```json
{
  "adIdentifier": "user456",
  "firstName": "Jane",
  "lastName": "Doe",
  "agencyCode": "NIORT",
  "presentation": "Développeuse Java expérimentée.",
  "photoUrl": "https://example.com/photo.jpg",
  "tags": [
    {
      "type": "EXPERTISE",
      "value": "Java"
    }
  ],
  "tools": [
    {
      "type": "OFFICIAL",
      "toolId": "TEAMS",
      "name": "Microsoft Teams",
      "description": "Collaboration platform",
      "url": "https://teams.microsoft.com",
      "visible": true,
      "position": 1
    },
    {
      "type": "PERSONAL",
      "toolId": "8f4a2c91-6d3e-4b75-9a12-1c8e5f7d203a",
      "name": "My personal tool",
      "description": "Personal description",
      "url": "https://example.com",
      "visible": true,
      "position": 2
    }
  ]
}
```

*Les données ci-dessus sont illustratives.*

**Codes de réponse**

| Code HTTP       | Signification                                             |
|-----------------|-----------------------------------------------------------|
| `200 OK`        | Profil du collaborateur récupéré avec succès.             |
| `404 Not Found` | Aucun collaborateur ne correspond à l'identifiant fourni. |

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour récupérer et construire les données du profil.
- `CollaboratorRepository` pour accéder aux documents MongoDB.
- `ToolRepository` pour récupérer le catalogue officiel des outils.
- `CollaboratorMapper` pour convertir le modèle en DTO.
- `CollaboratorPublicProfileResponse` pour définir la structure du profil retourné.
- `CollaboratorToolResponse` pour représenter les outils.
- `TagResponse` pour représenter les tags.
- Les règles d'accès à cet endpoint, notamment les conditions permettant
  à un collaborateur de consulter le profil d'un autre collaborateur,
  restent à définir et à valider avec Alltech.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur et `findAll()` du
`ToolRepository` pour récupérer le catalogue officiel.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`
- `CollaboratorMapperTest`

Les tests vérifient notamment :

- La récupération d'un profil existant.
- La gestion d'un collaborateur introuvable.
- Le filtrage des outils officiels masqués.
- Le filtrage des outils personnels masqués.
- La visibilité par défaut des outils officiels sans préférence.
- La conversion du modèle en DTO public.
- La délégation de la requête au service depuis le contrôleur.

**État actuel**

L'endpoint `GET /api/collaborators/{id}` est implémenté et validé.

- Tests automatisés du service, du contrôleur et du mapper validés.
- Requête réelle vérifiée avec succès dans Postman.
- Vérification du profil public, de l'exclusion des données personnelles et du filtrage des outils masqués.

Les règles définitives d'authentification et d'autorisation restent à confirmer avec Alltech.

### 5.3 Rechercher des collaborateurs dans l'annuaire

Cette API permet de rechercher des collaborateurs dans l'annuaire ECA à partir d'une expression textuelle unique.

Elle vise notamment à faciliter l'identification des collaborateurs selon leur identité, leur agence,
leur profession, leurs clients, leurs missions et les sujets sur lesquels ils peuvent être sollicités.

**Endpoint**

| Propriété            | Valeur                                |
|----------------------|---------------------------------------|
| Méthode HTTP         | `GET`                                 |
| Endpoint             | `/api/collaborators/search`           |
| Paramètre de chemin  | Aucun                                 |
| Paramètre de requête | `q` : expression de recherche         |
| Type du paramètre    | `String`                              |
| Valeur par défaut    | `""` (chaîne vide)                    |
| Corps de la requête  | Aucun                                 |
| Réponse nominale     | `200 OK`                              |
| Type de réponse      | `List<CollaboratorDirectoryResponse>` |

**Exemples de requêtes**

Recherche d'un sujet et d'une agence :

```http
GET /api/collaborators/search?q=Java%20NIORT
```

Recherche par identité :

```http
GET /api/collaborators/search?q=Jean%20Dupont
```

Recherche par profession :

```http
GET /api/collaborators/search?q=Backend%20Developer
```

Récupération de l'ensemble des collaborateurs :

```http
GET /api/collaborators/search
```

**Fonctionnement de la recherche**

Le contrôleur récupère le paramètre `q` et le transmet à `CollaboratorService.searchCollaborators(query)`.

Le service délègue la recherche à `CollaboratorRepository.search(query)`, puis convertit chaque collaborateur retourné
en `CollaboratorDirectoryResponse` à l'aide de `CollaboratorMapper.toDirectoryResponse()`.

La recherche est exécutée par l'implémentation personnalisée `CollaboratorSearchRepositoryImpl`, qui utilise
`MongoTemplate` et des critères MongoDB.

Les champs actuellement examinés sont :

| Champ ou donnée    | Mode de recherche                         |
|--------------------|-------------------------------------------|
| `firstName`        | Recherche textuelle insensible à la casse |
| `lastName`         | Recherche textuelle insensible à la casse |
| `agencyCode`       | Recherche textuelle insensible à la casse |
| Tags `SOLICITABLE` | Recherche sur la valeur du tag            |
| Tags `profession`  | Recherche sur la valeur du tag            |
| Tags `client`      | Recherche sur la valeur du tag            |
| Tags `mission`     | Recherche sur la valeur du tag            |
| Tags `EXPERTISE`   | Exclus de la recherche par valeur de tag  |

La recherche utilise une logique combinant `AND` et `OR` :

- Les différents termes de l'expression sont combinés avec une condition `AND`.
- Pour chaque terme, une condition `OR` est appliquée entre les différents champs recherchés.
- Chaque terme doit donc correspondre à au moins un des champs examinés pour que le collaborateur soit retourné.
- La correspondance textuelle est insensible à la casse.

Par exemple, pour `Java NIORT` :

- Le terme `Java` doit correspondre à au moins un champ recherché.
- Le terme `NIORT` doit également correspondre à au moins un champ recherché.
- Les deux conditions doivent être satisfaites par le même collaborateur.

Cette approche permet de combiner plusieurs critères dans une seule expression, sans imposer au frontend de construire
plusieurs paramètres de recherche.

**Distinction entre expertise et disponibilité pour sollicitation**

Les tags `EXPERTISE` et `SOLICITABLE` représentent deux informations fonctionnelles distinctes :

- `EXPERTISE` indique qu'un collaborateur possède une compétence ou une connaissance dans un domaine.
- `SOLICITABLE` indique qu'un collaborateur accepte d'être sollicité sur un sujet.

Les tags `EXPERTISE` sont volontairement exclus des critères de recherche par valeur de tag.

En revanche, l'implémentation actuelle autorise également les correspondances sur les tags `profession`, `client` et
`mission`. La recherche ne garantit donc pas encore qu'une recherche de sujet corresponde exclusivement à un tag
`SOLICITABLE`.

Cette distinction devra être prise en compte lors de la validation fonctionnelle de la recherche avec Alltech.

**Comportement sans critère de recherche**

Lorsque `q` est absent ou vide, aucune condition de filtrage n'est appliquée.

L'ensemble des collaborateurs enregistrés est alors retourné.

Les résultats sont triés :

1. Par nom (`lastName`) en ordre croissant.
2. Puis par prénom (`firstName`) en ordre croissant.

Aucune pagination n'est actuellement appliquée.

**Exemple de réponse**

```json
[
  {
    "adIdentifier": "user123",
    "firstName": "John",
    "lastName": "Doe",
    "agencyCode": "NIORT",
    "professions": [
      "Backend Developer"
    ],
    "photoUrl": "https://example.com/photo.jpg",
    "presentation": "Développeur Java.",
    "solicitableTags": [
      "Java",
      "Spring Boot"
    ]
  }
]
```

Les données ci-dessus sont illustratives.

**Structure de la réponse**

Chaque élément de la liste correspond à un collaborateur et utilise le DTO `CollaboratorDirectoryResponse`.

La réponse ne contient pas l'ensemble des informations du profil personnel ou public. Elle expose uniquement les données
nécessaires à l'affichage d'un résultat dans l'annuaire.

Les professions et les sujets sur lesquels le collaborateur accepte d'être sollicité sont retournés sous forme de listes
distinctes.

**Codes de réponse**

| Code HTTP | Signification                                                            |
|-----------|--------------------------------------------------------------------------|
| `200 OK`  | Recherche exécutée avec succès. La réponse peut contenir une liste vide. |

**Implémentation technique**

L'implémentation est répartie entre les composants suivants :

| Couche     | Classe ou méthode                              | Responsabilité                                                        |
|------------|------------------------------------------------|-----------------------------------------------------------------------|
| Controller | `CollaboratorController.searchCollaborators()` | Reçoit le paramètre `q` et expose l'endpoint HTTP.                    |
| Service    | `CollaboratorService.searchCollaborators()`    | Délègue la recherche au repository et convertit les résultats en DTO. |
| Repository | `CollaboratorRepository.search()`              | Expose l'opération de recherche personnalisée.                        |
| Repository | `CollaboratorSearchRepository`                 | Définit le contrat de recherche personnalisé.                         |
| Repository | `CollaboratorSearchRepositoryImpl`             | Implémente la recherche MongoDB avec `MongoTemplate`.                 |
| Mapper     | `CollaboratorMapper.toDirectoryResponse()`     | Convertit un document Collaborator en DTO d'annuaire.                 |
| DTO        | `CollaboratorDirectoryResponse`                | Définit les données exposées pour chaque résultat.                    |
| Modèle     | `Collaborator`                                 | Document MongoDB interrogé pour la recherche.                         |

La recherche personnalisée est intégrée à `CollaboratorRepository`, qui étend à la fois
`MongoRepository<Collaborator, String>` et `CollaboratorSearchRepository`.

**Tests automatisés**

La fonctionnalité est couverte par les tests suivants :

- `CollaboratorRepositoryTest`
- `CollaboratorMapperTest`
- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests du repository couvrent notamment :

- La recherche par prénom.
- La recherche par nom.
- La recherche par agence.
- La recherche par valeur de tag.
- La recherche insensible à la casse.
- La recherche multi-termes.
- La recherche par tags `SOLICITABLE`, `profession`, `client` et `mission`.
- L'exclusion des tags `EXPERTISE` de la recherche par valeur de tag.
- Le retour de tous les collaborateurs lorsque la recherche est vide.
- Le tri alphabétique des résultats.

Les tests du mapper vérifient la conversion des données du collaborateur, notamment l'extraction des professions et des
tags `SOLICITABLE` dans deux listes distinctes.

Les tests du service vérifient la délégation au repository, la conversion des résultats et le retour d'une liste vide
lorsqu'aucun collaborateur ne correspond.

Les tests du contrôleur vérifient la transmission du paramètre de recherche au service et le retour des résultats.

**Points restant à valider**

- Valider les règles d'accès à l'annuaire et aux profils avec Alltech.
- Évaluer ultérieurement la nécessité d'une pagination si le volume de collaborateurs le justifie.

**État actuel**

L'endpoint `GET /api/collaborators/search` est implémenté et validé.

- Tests automatisés des couches repository, mapper, service et controller validés.
- Requête réelle vérifiée avec succès dans Postman.
- Vérification des recherches par identité, agence, profession, client, mission et recherche multi-termes.

La validation fonctionnelle des règles de recherche et des droits d'accès reste à confirmer avec Alltech.

### 5.4 Modifier son propre profil

Cet endpoint permet au collaborateur authentifié de modifier les informations éditables de son profil personnel.

Les informations d'identité et les données provenant de l'annuaire Active Directory ne sont pas modifiables par cette
opération.

**Endpoint**

| Propriété             | Valeur                                          |
|-----------------------|-------------------------------------------------|
| Méthode HTTP          | `PATCH`                                         |
| Endpoint              | `/api/collaborators/me`                         |
| Description           | Modifier le profil du collaborateur authentifié |
| Paramètres de chemin  | Aucun                                           |
| Paramètres de requête | Aucun                                           |
| Corps de la requête   | `CollaboratorProfileUpdateRequest`              |
| Authentification      | Requise                                         |
| Réponse nominale      | `200 OK`                                        |
| Type de réponse       | `CollaboratorPersonalProfileResponse`           |

**Exemple de requête**

```http
PATCH /api/collaborators/me
Content-Type: application/json
```

```json
{
  "presentation": "Développeur Java et Spring Boot.",
  "photoUrl": "https://example.com/new-photo.jpg",
  "addTags": [
    {
      "type": "EXPERTISE",
      "value": "Java"
    },
    {
      "type": "SOLICITABLE",
      "value": "Spring Boot"
    }
  ],
  "removeTags": [
    {
      "type": "EXPERTISE",
      "value": "JavaScript"
    }
  ]
}
```

**Fonctionnement**

L'identifiant AD du collaborateur est extrait du contexte d'authentification à partir de `Principal.getName()`.

Cet identifiant est utilisé pour rechercher le document correspondant dans la collection MongoDB `collaborators`.

Seules les informations éditables du profil sont modifiées :

- `presentation`
- `photoUrl`
- Les tags associés au collaborateur.

Les champs d'identité (`adIdentifier`, `firstName`, `lastName`, `email`, `agencyCode`) ne sont pas modifiables par cet
endpoint.

L'état de l'onboarding (`onboardingCompleted`) et les préférences d'outils ne sont pas modifiables par cette opération.

**Gestion des champs facultatifs**

Les champs `presentation` et `photoUrl` utilisent une gestion tenant compte de leur présence dans la requête :

| Situation                              | Comportement                       |
|----------------------------------------|------------------------------------|
| Champ absent                           | La valeur existante est conservée. |
| Champ fourni avec une valeur           | La valeur est mise à jour.         |
| Champ fourni explicitement avec `null` | La valeur existante est supprimée. |

**Gestion des tags**

Les tags sont gérés individuellement au moyen de deux propriétés :

- `addTags` : ajoute les tags fournis sans remplacer les tags existants.
- `removeTags` : supprime les tags correspondant aux couples `type` / `value` fournis.

Les règles appliquées sont les suivantes :

- Les tags existants sont conservés lorsqu'aucune opération ne les concerne.
- L'ajout d'un tag déjà présent ne crée pas de doublon.
- La suppression d'un tag inexistant ne provoque pas d'erreur.
- La comparaison des types et des valeurs est insensible à la casse.
- Les opérations d'ajout et de suppression peuvent être combinées dans une même requête.

**Réponse**

L'endpoint retourne le profil personnel actualisé sous la forme d'un `CollaboratorPersonalProfileResponse`.

La réponse comprend notamment les informations personnelles, les tags actualisés et la liste fusionnée des outils
officiels et personnels.

**Codes de réponse**

| Code HTTP         | Signification                                                  |
|-------------------|----------------------------------------------------------------|
| `200 OK`          | Profil modifié avec succès.                                    |
| `400 Bad Request` | Requête invalide ou données non conformes aux validations.     |
| `404 Not Found`   | Aucun collaborateur ne correspond à l'identifiant authentifié. |

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour appliquer les modifications au profil.
- `CollaboratorRepository` pour récupérer et sauvegarder le document MongoDB.
- `CollaboratorMapper` pour construire la réponse.
- `CollaboratorProfileUpdateRequest` pour définir les données reçues.
- `TagUpdateRequest` pour représenter les tags à ajouter ou supprimer.
- `CollaboratorPersonalProfileResponse` pour définir la structure du profil retourné.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur, puis `save()` pour
persister les modifications.

La réponse est construite à partir du profil actualisé et du catalogue officiel des outils.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests du service vérifient notamment :

- La modification de la présentation et de la photo.
- L'ajout et la suppression de tags.
- La conservation des tags non concernés.
- La gestion d'un collaborateur introuvable.

Les tests du contrôleur vérifient la délégation au service et l'utilisation de l'identifiant du collaborateur
authentifié.

**État actuel**

L'endpoint `PATCH /api/collaborators/me` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Désérialisation JSON vérifiée avec succès dans Postman.
- Modification de la présentation, de la photo et des tags vérifiée.
- Gestion des champs absents et des valeurs explicitement nulles vérifiée.

L'intégration avec le mécanisme d'authentification externe reste à confirmer.

### 5.5 Ajouter un outil personnel

Cet endpoint permet au collaborateur authentifié d'ajouter un outil personnel à son profil.

Les outils personnels sont enregistrés directement dans le document MongoDB du collaborateur, dans la propriété
`personalTools`.

Ils sont indépendants du catalogue officiel des outils et peuvent être ajoutés librement par chaque collaborateur.

**Endpoint**

| Propriété             | Valeur                                                            |
|-----------------------|-------------------------------------------------------------------|
| Méthode HTTP          | `POST`                                                            |
| Endpoint              | `/api/collaborators/me/personal-tools`                            |
| Description           | Ajouter un outil personnel au profil du collaborateur authentifié |
| Paramètres de chemin  | Aucun                                                             |
| Paramètres de requête | Aucun                                                             |
| Corps de la requête   | `PersonalToolCreateRequest`                                       |
| Authentification      | Requise                                                           |
| Réponse nominale      | `200 OK`                                                          |
| Type de réponse       | `CollaboratorToolResponse`                                        |

**Exemple de requête**

```http
POST /api/collaborators/me/personal-tools
Content-Type: application/json
```

```json
{
  "name": "My Dashboard",
  "description": "Personal project dashboard",
  "url": "https://example.com/dashboard",
  "visible": true,
  "position": 2
}
```

**Fonctionnement**

L'identifiant AD du collaborateur est extrait du contexte d'authentification à partir de `Principal.getName()`.

Cet identifiant permet de retrouver le document correspondant dans la collection MongoDB `collaborators`.

L'outil personnel est ensuite créé et ajouté à la liste `personalTools` du collaborateur.

Son identifiant est généré automatiquement par le backend. Il n'est pas fourni par le client.

Les valeurs par défaut appliquées lorsque les propriétés facultatives ne sont pas renseignées sont :

- `visible = true`
- `position = 0`

Le document du collaborateur est sauvegardé après l'ajout de l'outil.

**Exemple de réponse**

```json
{
  "type": "PERSONAL",
  "toolId": "8f4a2c91-6d3e-4b75-9a12-1c8e5f7d203a",
  "name": "My Dashboard",
  "description": "Personal project dashboard",
  "url": "https://example.com/dashboard",
  "visible": true,
  "position": 2
}
```

*Les données ci-dessus sont illustratives. L'identifiant est généré par le backend.*

**Codes de réponse**

| Code HTTP         | Signification                                                  |
|-------------------|----------------------------------------------------------------|
| `200 OK`          | Outil personnel ajouté avec succès.                            |
| `400 Bad Request` | Requête invalide ou données non conformes aux validations.     |
| `404 Not Found`   | Aucun collaborateur ne correspond à l'identifiant authentifié. |

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour créer et ajouter l'outil personnel.
- `CollaboratorRepository` pour récupérer et sauvegarder le document MongoDB.
- `PersonalToolCreateRequest` pour définir les données reçues.
- `CollaboratorToolResponse` pour définir la structure de réponse.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur, puis `save()` pour
persister l'ajout.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests du service vérifient notamment :

- L'ajout d'un outil personnel au collaborateur.
- La génération d'un identifiant pour le nouvel outil.
- La conservation des propriétés transmises.
- L'application des valeurs par défaut lorsque `visible` et `position` ne sont pas renseignés.
- La gestion d'un collaborateur introuvable.
- La sauvegarde du document du collaborateur.

Les tests du contrôleur vérifient la délégation au service et l'utilisation de l'identifiant du collaborateur
authentifié.

**État actuel**

L'endpoint `POST /api/collaborators/me/personal-tools` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Création d'un outil personnel vérifiée avec succès dans Postman.
- Génération de l'identifiant et retour des propriétés de l'outil vérifiés.

### 5.6 Modifier un outil personnel

Cet endpoint permet au collaborateur authentifié de modifier un outil personnel associé à son profil.

Seuls les outils personnels enregistrés dans le document du collaborateur peuvent être modifiés. Les outils du catalogue
officiel ne sont pas modifiables via cet endpoint.

**Endpoint**

| Propriété             | Valeur                                                   |
|-----------------------|----------------------------------------------------------|
| Méthode HTTP          | `PATCH`                                                  |
| Endpoint              | `/api/collaborators/me/personal-tools/{toolId}`          |
| Description           | Modifier un outil personnel du collaborateur authentifié |
| Paramètre de chemin   | `toolId` : identifiant de l'outil personnel              |
| Paramètres de requête | Aucun                                                    |
| Corps de la requête   | `PersonalToolUpdateRequest`                              |
| Authentification      | Requise                                                  |
| Réponse nominale      | `200 OK`                                                 |
| Type de réponse       | `CollaboratorToolResponse`                               |

**Exemple de requête**

```http
PATCH /api/collaborators/me/personal-tools/8f4a2c91-6d3e-4b75-9a12-1c8e5f7d203a
Content-Type: application/json
```

```json
{
  "name": "Updated Dashboard",
  "description": "Updated project dashboard",
  "url": "https://example.com/updated-dashboard",
  "visible": false,
  "position": 3
}
```

**Fonctionnement**

L'identifiant AD du collaborateur est extrait du contexte d'authentification à partir de `Principal.getName()`.

Cet identifiant permet de retrouver le document correspondant dans la collection MongoDB `collaborators`.

Le service recherche ensuite l'outil dans la liste `personalTools` du collaborateur à partir de son identifiant
`toolId`.

Seul l'outil personnel correspondant est modifié. Les autres outils personnels et les préférences des outils officiels
restent inchangés.

**Gestion des champs facultatifs**

La requête utilise une logique de mise à jour partielle :

| Situation                                      | Comportement                            |
|------------------------------------------------|-----------------------------------------|
| Champ absent                                   | La valeur existante est conservée.      |
| Champ fourni avec une valeur                   | La valeur est mise à jour.              |
| `description` fourni explicitement avec `null` | La description existante est supprimée. |

Les champs modifiables sont :

- `name` : nom de l'outil.
- `description` : description facultative.
- `url` : URL de l'outil.
- `visible` : visibilité de l'outil.
- `position` : position de l'outil dans la liste.

Le nom et l'URL ne peuvent pas être vides. La visibilité ne peut pas être nulle et la position doit être supérieure ou
égale à zéro.

L'identifiant de l'outil ne peut pas être modifié.

**Exemple de réponse**

```json
{
  "type": "PERSONAL",
  "toolId": "8f4a2c91-6d3e-4b75-9a12-1c8e5f7d203a",
  "name": "Updated Dashboard",
  "description": "Updated project dashboard",
  "url": "https://example.com/updated-dashboard",
  "visible": false,
  "position": 3
}
```

**Codes de réponse**

| Code HTTP         | Signification                                                                               |
|-------------------|---------------------------------------------------------------------------------------------|
| `200 OK`          | Outil personnel modifié avec succès.                                                        |
| `400 Bad Request` | Requête invalide ou données non conformes aux validations.                                  |
| `404 Not Found`   | Collaborateur introuvable, sous réserve de la configuration de gestion des exceptions HTTP. |

Le traitement HTTP d'un identifiant d'outil personnel inexistant reste à préciser : le service déclenche actuellement
une `IllegalArgumentException`.

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour appliquer les modifications à l'outil personnel.
- `CollaboratorRepository` pour récupérer et sauvegarder le document MongoDB.
- `PersonalToolUpdateRequest` pour définir les données reçues.
- `CollaboratorToolResponse` pour définir la structure de réponse.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur, recherche l'outil personnel
dans sa liste `personalTools`, puis utilise `save()` pour persister les modifications.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests du service vérifient notamment :

- La modification de tous les champs d'un outil personnel.
- La modification de certains champs sans altérer les autres.
- La suppression de la description par une valeur explicitement nulle.
- Le rejet des noms et URL vides.
- Le rejet d'une visibilité nulle et d'une position négative.
- La gestion d'un outil personnel introuvable.
- La gestion d'un collaborateur introuvable.
- La sauvegarde du document du collaborateur.

Les tests du contrôleur vérifient la délégation au service et l'utilisation de l'identifiant du collaborateur
authentifié.

**État actuel**

L'endpoint `PATCH /api/collaborators/me/personal-tools/{toolId}` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Désérialisation JSON vérifiée avec succès dans Postman.
- Modification des propriétés de l'outil vérifiée.
- Gestion des champs facultatifs et de la description explicitement nulle prise en charge.

### 5.7 Gérer les préférences des outils officiels

Cet endpoint permet au collaborateur authentifié de définir les préférences d'affichage et d'organisation des outils du
catalogue officiel.

Les préférences sont enregistrées dans la propriété `toolPreferences` du document MongoDB du collaborateur.

**Endpoint**

| Propriété             | Valeur                                         |
|-----------------------|------------------------------------------------|
| Méthode HTTP          | `PUT`                                          |
| Endpoint              | `/api/collaborators/me/tool-preferences`       |
| Description           | Remplacer les préférences des outils officiels |
| Paramètres de chemin  | Aucun                                          |
| Paramètres de requête | Aucun                                          |
| Corps de la requête   | `List<ToolPreferenceUpdateRequest>`            |
| Authentification      | Requise                                        |
| Réponse nominale      | `204 No Content`                               |

**Exemple de requête**

```http
PUT /api/collaborators/me/tool-preferences
Content-Type: application/json
```

```json
[
  {
    "toolId": "TEAMS",
    "visible": true,
    "position": 0
  },
  {
    "toolId": "MOOCIT",
    "visible": false,
    "position": 1
  },
  {
    "toolId": "ELEVO",
    "visible": true,
    "position": 2
  }
]
```

**Fonctionnement**

L'identifiant AD du collaborateur est extrait du contexte d'authentification à partir de `Principal.getName()`.

Cet identifiant permet de retrouver le document correspondant dans la collection MongoDB `collaborators`.

La liste reçue remplace intégralement les préférences précédemment enregistrées dans `toolPreferences`.

Chaque préférence contient :

- `toolId` : identifiant d'un outil du catalogue officiel.
- `visible` : indique si l'outil doit être affiché.
- `position` : position de l'outil dans la liste.

Les règles appliquées sont les suivantes :

- Chaque `toolId` doit correspondre à un outil existant dans le catalogue officiel (`tools`).
- Un même identifiant d'outil ne peut apparaître qu'une seule fois dans la requête.
- Les positions doivent être supérieures ou égales à zéro.
- Une liste vide supprime toutes les préférences enregistrées et rétablit ainsi les valeurs par défaut.
- Les outils personnels (`personalTools`) ne sont pas concernés par cette opération.
- Les préférences sont propres au collaborateur authentifié.

Lorsqu'aucune préférence n'est enregistrée pour un outil officiel, les valeurs par défaut restent :

- `visible = true`
- `position = 0`

**Codes de réponse**

| Code HTTP         | Signification                                                                                                                         |
|-------------------|---------------------------------------------------------------------------------------------------------------------------------------|
| `204 No Content`  | Préférences remplacées avec succès.                                                                                                   |
| `400 Bad Request` | Requête invalide, identifiant dupliqué ou outil officiel inexistant, sous réserve de la configuration de gestion des exceptions HTTP. |
| `404 Not Found`   | Aucun collaborateur ne correspond à l'identifiant authentifié.                                                                        |

**Implémentation technique**

L'endpoint utilise les composants suivants :

- `CollaboratorController` pour exposer l'endpoint HTTP.
- `CollaboratorService` pour valider et remplacer les préférences.
- `CollaboratorRepository` pour récupérer et sauvegarder le document MongoDB.
- `ToolRepository` pour vérifier l'existence des outils dans le catalogue officiel.
- `ToolPreferenceUpdateRequest` pour définir les données reçues.
- `ToolPreference` pour représenter les préférences enregistrées dans le document collaborateur.

Le service utilise `findById()` du `CollaboratorRepository` pour récupérer le collaborateur, `findAll()` du
`ToolRepository` pour vérifier les identifiants des outils, puis `save()` pour persister les nouvelles préférences.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests du service vérifient notamment :

- Le remplacement des préférences existantes.
- La conservation des outils personnels.
- La suppression de toutes les préférences avec une liste vide.
- Le rejet des identifiants d'outils dupliqués.
- Le rejet des identifiants absents du catalogue officiel.
- La gestion d'un collaborateur introuvable.
- La sauvegarde du document du collaborateur.

Les tests du contrôleur vérifient la délégation au service et l'utilisation de l'identifiant du collaborateur
authentifié.

**État actuel**

L'endpoint `PUT /api/collaborators/me/tool-preferences` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Requête réelle vérifiée avec succès dans Postman.
- Modification de la visibilité et de la position des outils officiels vérifiée.
- Réponse `204 No Content` confirmée.

### 5.8 Suppression d'un outil personnel

**Endpoint**

`DELETE /api/collaborators/me/personal-tools/{toolId}`

**Description**

Permet au collaborateur authentifié de supprimer un outil personnel de son profil.

**Paramètres**

| Paramètre | Type   | Description                                   |
|-----------|--------|-----------------------------------------------|
| `toolId`  | String | Identifiant de l'outil personnel à supprimer. |

**Réponse**

- `204 No Content` : suppression effectuée avec succès.

**Implémentation technique**

- `CollaboratorController` expose l'endpoint HTTP.
- `CollaboratorService` recherche et supprime l'outil personnel correspondant.
- `CollaboratorRepository` sauvegarde le document collaborateur modifié.

La suppression porte uniquement sur les outils personnels du collaborateur authentifié. Les outils officiels du
catalogue ne peuvent pas être supprimés via cet endpoint.

Si l'outil personnel n'existe pas, le service lève une `IllegalArgumentException`. Le traitement HTTP de cette exception
reste à définir.

**Tests automatisés**

Le comportement est couvert par :

- `CollaboratorServiceTest`
- `CollaboratorControllerTest`

Les tests vérifient notamment :

- La suppression d'un outil personnel existant.
- La conservation des autres outils personnels.
- La gestion d'un outil personnel introuvable.
- La gestion d'un collaborateur introuvable.
- La délégation de la suppression au service avec l'identifiant du collaborateur authentifié.

**État actuel**

L'endpoint `DELETE /api/collaborators/me/personal-tools/{toolId}` est implémenté et validé.

- Tests automatisés du service et du contrôleur validés.
- Suppression d'un outil personnel vérifiée avec succès dans Postman.
- Réponse `204 No Content` confirmée.

### 5.9 DTO de réponse et de requête

L'API utilise deux DTO distincts pour représenter les profils des collaborateurs, selon le contexte de consultation.

**DTO : `CollaboratorPersonalProfileResponse`**

Utilisé par `GET /api/collaborators/me`.

Il contient les informations complètes du profil personnel du collaborateur :

| Champ                 | Type                           | Description                                      |
|-----------------------|--------------------------------|--------------------------------------------------|
| `adIdentifier`        | String                         | Identifiant AD du collaborateur.                 |
| `firstName`           | String                         | Prénom du collaborateur.                         |
| `lastName`            | String                         | Nom du collaborateur.                            |
| `email`               | String                         | Adresse e-mail du collaborateur.                 |
| `agencyCode`          | String                         | Code de l'agence.                                |
| `presentation`        | String                         | Présentation du collaborateur.                   |
| `photoUrl`            | String                         | URL de la photo du collaborateur.                |
| `onboardingCompleted` | boolean                        | Indique si l'onboarding est terminé.             |
| `tags`                | List<TagResponse>              | Tags associés au profil.                         |
| `tools`               | List<CollaboratorToolResponse> | Outils officiels et personnels, visibles ou non. |

**DTO : `CollaboratorPublicProfileResponse`**

Utilisé par `GET /api/collaborators/{id}`.

Il expose uniquement les informations destinées à la consultation du profil d'un autre collaborateur :

| Champ          | Type                           | Description                              |
|----------------|--------------------------------|------------------------------------------|
| `adIdentifier` | String                         | Identifiant AD du collaborateur.         |
| `firstName`    | String                         | Prénom du collaborateur.                 |
| `lastName`     | String                         | Nom du collaborateur.                    |
| `agencyCode`   | String                         | Code de l'agence.                        |
| `presentation` | String                         | Présentation du collaborateur.           |
| `photoUrl`     | String                         | URL de la photo du collaborateur.        |
| `tags`         | List<TagResponse>              | Tags associés au profil.                 |
| `tools`        | List<CollaboratorToolResponse> | Outils officiels et personnels visibles. |

**DTO partagé : `CollaboratorToolResponse`**

| Champ         | Type    | Description                                                                 |
|---------------|---------|-----------------------------------------------------------------------------|
| `type`        | String  | Type d'outil : `OFFICIAL` ou `PERSONAL`.                                    |
| `toolId`      | String  | Identifiant de l'outil officiel ou identifiant généré de l'outil personnel. |
| `name`        | String  | Nom de l'outil.                                                             |
| `description` | String  | Description de l'outil, facultative.                                        |
| `url`         | String  | URL permettant d'accéder à l'outil.                                         |
| `visible`     | boolean | Indique si l'outil est visible.                                             |
| `position`    | int     | Position de l'outil dans la liste.                                          |

**DTO partagé : `TagResponse`**

| Champ   | Type   | Description    |
|---------|--------|----------------|
| `type`  | String | Type de tag.   |
| `value` | String | Valeur du tag. |

**DTO de requête : `CollaboratorProfileUpdateRequest`**

Utilisé par `PATCH /api/collaborators/me`.

| Champ          | Type                     | Description                                                                                   |
|----------------|--------------------------|-----------------------------------------------------------------------------------------------|
| `presentation` | `JsonNode`               | Nouvelle présentation. Permet de distinguer un champ absent d'une valeur explicitement nulle. |
| `photoUrl`     | `JsonNode`               | Nouvelle URL de photo. Permet de distinguer un champ absent d'une valeur explicitement nulle. |
| `addTags`      | `List<TagUpdateRequest>` | Liste des tags à ajouter au profil.                                                           |
| `removeTags`   | `List<TagUpdateRequest>` | Liste des tags à supprimer du profil.                                                         |

Les champs `presentation` et `photoUrl` utilisent `JsonNode` afin de distinguer trois situations :

- Champ absent : la valeur existante est conservée.
- Champ fourni avec une valeur : la valeur est mise à jour.
- Champ fourni explicitement avec `null` : la valeur existante est supprimée.

**DTO de requête : `TagUpdateRequest`**

Utilisé pour les opérations d'ajout et de suppression de tags.

| Champ   | Type     | Description                       |
|---------|----------|-----------------------------------|
| `type`  | `String` | Type du tag. Champ obligatoire.   |
| `value` | `String` | Valeur du tag. Champ obligatoire. |

Les champs `type` et `value` font l'objet d'une validation `@NotBlank`.

**DTO de requête : `PersonalToolCreateRequest`**

Utilisé par `POST /api/collaborators/me/personal-tools`.

| Champ         | Type      | Description                                                 |
|---------------|-----------|-------------------------------------------------------------|
| `name`        | `String`  | Nom de l'outil. Champ obligatoire.                          |
| `description` | `String`  | Description facultative de l'outil.                         |
| `url`         | `String`  | URL de l'outil. Champ obligatoire.                          |
| `visible`     | `Boolean` | Indique si l'outil est visible. Valeur par défaut : `true`. |
| `position`    | `Integer` | Position de l'outil dans la liste. Valeur par défaut : `0`. |

L'identifiant de l'outil (`id`) est généré automatiquement par le backend et ne fait pas partie du DTO de requête.

**DTO de requête : `PersonalToolUpdateRequest`**

Utilisé par `PATCH /api/collaborators/me/personal-tools/{toolId}`.

| Champ         | Type       | Description                                                                              |
|---------------|------------|------------------------------------------------------------------------------------------|
| `name`        | `JsonNode` | Nouveau nom de l'outil.                                                                  |
| `description` | `JsonNode` | Nouvelle description. Une valeur explicitement nulle permet de supprimer la description. |
| `url`         | `JsonNode` | Nouvelle URL de l'outil.                                                                 |
| `visible`     | `JsonNode` | Nouvelle visibilité de l'outil.                                                          |
| `position`    | `JsonNode` | Nouvelle position dans la liste.                                                         |

Tous les champs sont facultatifs. Les propriétés utilisent `JsonNode` afin de distinguer un champ absent d'une valeur
explicitement nulle.

- Champ absent : la valeur existante est conservée.
- Champ fourni avec une valeur : la valeur est mise à jour.
- `description` fourni explicitement avec `null` : la description est supprimée.
- `name`, `url`, `visible` et `position` fournis explicitement avec `null` : la requête est rejetée.

Les champs `name` et `url` ne peuvent pas être vides. La valeur de `visible` ne peut pas être nulle et `position` doit
être supérieure ou égale à zéro.

L'identifiant `toolId` est fourni dans le chemin de la requête et ne peut pas être modifié.

**DTO de requête : `ToolPreferenceUpdateRequest`**

Utilisé par `PUT /api/collaborators/me/tool-preferences`.

| Champ      | Type      | Description                                                           |
|------------|-----------|-----------------------------------------------------------------------|
| `toolId`   | `String`  | Identifiant de l'outil du catalogue officiel. Obligatoire.            |
| `visible`  | `Boolean` | Indique si l'outil est visible. Champ obligatoire.                    |
| `position` | `Integer` | Position de l'outil dans la liste. Valeur supérieure ou égale à zéro. |

Les trois champs sont obligatoires.

Le `toolId` doit correspondre à un outil existant dans le catalogue officiel. Les identifiants dupliqués sont rejetés.

La requête est une liste complète : elle remplace les préférences précédemment enregistrées. Une liste vide permet de
supprimer toutes les préférences.

**Architecture technique**

L'API Collaborators suit une architecture en couches :

| Couche      | Classe                                | Responsabilité                                                                                                                                                                                 |
|-------------|---------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Controller  | `CollaboratorController`              | Expose les endpoints HTTP des profils, de la modification du profil personnel, de la recherche dans l'annuaire et de la gestion des outils personnels et des préférences des outils officiels. |
| Service     | `CollaboratorService`                 | Récupère les profils, construit les listes d'outils, orchestre la recherche, gère la modification du profil personnel, les outils personnels et les préférences des outils officiels.          |
| Repository  | `CollaboratorRepository`              | Assure l'accès aux documents MongoDB des collaborateurs et expose la recherche personnalisée.                                                                                                  |
| Repository  | `CollaboratorSearchRepository`        | Définit le contrat de recherche personnalisée des collaborateurs.                                                                                                                              |
| Repository  | `CollaboratorSearchRepositoryImpl`    | Implémente les critères de recherche avec `MongoTemplate`.                                                                                                                                     |
| Repository  | `ToolRepository`                      | Accède au catalogue officiel des outils.                                                                                                                                                       |
| Mapper      | `CollaboratorMapper`                  | Convertit les modèles Collaborator en DTO de réponse.                                                                                                                                          |
| DTO réponse | `CollaboratorPersonalProfileResponse` | Structure du profil personnel, incluant les informations modifiables et les outils du collaborateur.                                                                                           |
| DTO réponse | `CollaboratorPublicProfileResponse`   | Structure du profil consultable par les autres collaborateurs.                                                                                                                                 |
| DTO réponse | `CollaboratorDirectoryResponse`       | Structure d'un résultat de recherche dans l'annuaire.                                                                                                                                          |
| DTO réponse | `CollaboratorToolResponse`            | Structure des outils retournés dans les profils.                                                                                                                                               |
| DTO réponse | `TagResponse`                         | Structure des tags retournés dans les profils.                                                                                                                                                 |
| DTO requête | `CollaboratorProfileUpdateRequest`    | Structure des données transmises pour modifier le profil personnel.                                                                                                                            |
| DTO requête | `TagUpdateRequest`                    | Structure d'un tag à ajouter ou à supprimer lors de la modification du profil.                                                                                                                 |
| DTO requête | `PersonalToolCreateRequest`           | Structure des données transmises pour ajouter un outil personnel.                                                                                                                              |
| DTO requête | `PersonalToolUpdateRequest`           | Structure des données transmises pour modifier un outil personnel.                                                                                                                             |
| DTO requête | `ToolPreferenceUpdateRequest`         | Structure des données transmises pour définir les préférences des outils officiels.                                                                                                            |
| Modèle      | `Collaborator`                        | Représente un collaborateur dans MongoDB, avec ses informations personnelles, ses tags, ses préférences et ses outils personnels.                                                              |
| Modèle      | `Tool`                                | Représente un outil officiel dans MongoDB.                                                                                                                                                     |

**Collections MongoDB utilisées**

| Collection      | Utilisation                                                                      |
|-----------------|----------------------------------------------------------------------------------|
| `collaborators` | Stockage des profils, tags, préférences et outils personnels des collaborateurs. |
| `tools`         | Stockage du catalogue officiel des outils.                                       |

**Tests automatisés**

Les tests couvrent les couches suivantes :

| Couche     | Classe de test               | Vérifications                                                                                                                                                                                                                                                         |
|------------|------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Repository | `CollaboratorRepositoryTest` | Recherche des collaborateurs, critères textuels, tags, recherche multi-termes, exclusion des tags `EXPERTISE`, résultats vides et tri alphabétique.                                                                                                                   |
| Service    | `CollaboratorServiceTest`    | Récupération des profils, construction des listes d'outils, délégation de la recherche, modification des informations personnelles, gestion des tags, création, modification et suppression des outils personnels, remplacement des préférences des outils officiels. |
| Mapper     | `CollaboratorMapperTest`     | Conversion des modèles en DTO de profils et d'annuaire, extraction des professions et des tags `SOLICITABLE`.                                                                                                                                                         |
| Controller | `CollaboratorControllerTest` | Délégation des requêtes au service, recherche dans l'annuaire, modification du profil personnel, création, modification et suppression d'outils personnels, mise à jour des préférences des outils officiels et propagation des exceptions.                           |

**État actuel**

Les huit endpoints de la fonctionnalité Collaborators actuellement définis sont implémentés :

- `GET /api/collaborators/me` : récupération du profil personnel du collaborateur authentifié.
- `GET /api/collaborators/{id}` : récupération du profil consultable d'un collaborateur.
- `GET /api/collaborators/search` : recherche de collaborateurs dans l'annuaire.
- `PATCH /api/collaborators/me` : modification du profil personnel du collaborateur authentifié.
- `POST /api/collaborators/me/personal-tools` : ajout d'un outil personnel.
- `PATCH /api/collaborators/me/personal-tools/{toolId}` : modification d'un outil personnel.
- `DELETE /api/collaborators/me/personal-tools/{toolId}` : suppression d'un outil personnel.
- `PUT /api/collaborators/me/tool-preferences` : remplacement des préférences des outils officiels.

Les tests automatisés des couches repository, mapper, service et controller sont validés.

Les huit endpoints ont également été vérifiés avec des requêtes HTTP réelles dans Postman. Les opérations de lecture, de
recherche, de modification du profil, de gestion des outils personnels et de mise à jour des préférences ont été
vérifiées.

La gestion des mises à jour partielles repose sur `JsonNode` pour les DTO `CollaboratorProfileUpdateRequest` et
`PersonalToolUpdateRequest`. La désérialisation JSON et la distinction entre propriétés absentes et valeurs
explicitement nulles ont été vérifiées.

Aucun endpoint de la fonctionnalité Collaborators actuellement définie ne reste à implémenter.

**Dépendance externe**

La récupération et la modification du profil personnel reposent sur l'hypothèse que `Principal.getName()` retourne
l'identifiant AD du collaborateur authentifié.

L'intégration effective avec le mécanisme d'authentification externe reste à confirmer. Les vérifications locales dans
Postman ont été réalisées avec une valeur de repli temporaire pour l'identifiant du collaborateur.



# Référence API — ECA Backend

**Version :** 0.5  
**Date :** 01/12/2026  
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

La suite complète de tests du projet a été exécutée avec succès : **108 tests passés**.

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

La suite complète de tests du projet a été exécutée avec succès : **108 tests passés**.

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
      "toolId": null,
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
- `CollaboratorMapper` pour convertir le modèle en DTO.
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

L'endpoint `GET /api/collaborators/me` est implémenté et les tests automatisés associés sont validés.

L'intégration avec le mécanisme d'authentification externe reste à confirmer. L'implémentation suppose que
`Principal.getName()` retourne l'identifiant AD du collaborateur.

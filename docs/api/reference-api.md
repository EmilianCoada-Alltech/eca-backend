# Référence API — ECA Backend

**Version :** 0.3  
**Date :** 30/11/2026  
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

La suite complète de tests du projet a été exécutée avec succès : **97 tests passés**.

---

## 4. Tools

Cette API permettra de consulter le catalogue officiel des outils mis à disposition des collaborateurs.

Les outils sont enregistrés dans la collection MongoDB `tools`.

Les endpoints et les DTO de cette API restent à définir et à implémenter.

## 5. Collaborators

Cette API permettra de consulter et de gérer les profils des collaborateurs.

Les collaborateurs sont enregistrés dans la collection MongoDB `collaborators`. Leur document contient notamment les
informations de profil, les tags, les préférences d'outils et les outils personnels.

Les endpoints et les DTO de cette API restent à définir et à implémenter.

## 6. Notifications

Cette API permettra de consulter et de gérer les notifications destinées aux collaborateurs.

Les notifications sont enregistrées dans la collection MongoDB `notifications`.

Les endpoints et les DTO de cette API restent à définir et à implémenter.

## 7. Audit Logs

La collection MongoDB `audit_logs` est prévue pour conserver l'historique des opérations et des modifications effectuées
sur les données de l'application.

Les règles fonctionnelles de journalisation, les événements concernés et les modalités d'exposition éventuelle de cette
information par l'API restent à confirmer.

Aucun endpoint d'audit n'est défini à ce stade.
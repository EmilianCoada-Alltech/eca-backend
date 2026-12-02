# ECA – Guide de présentation technique

## 1. Présentation du projet

Le projet ECA (Espace Collaborateur Alltech) a pour objectif de centraliser
les informations relatives aux collaborateurs et aux agences Alltech,
ainsi que les outils mis à leur disposition et les notifications associées.

Ce support présente les principaux éléments techniques permettant de
comprendre et de mettre en œuvre la solution :

- La modélisation de la base de données MongoDB.
- L'initialisation de la base de données à l'aide de Liquibase.
- Le projet Java Spring Boot qui accompagne cette base de données.

Il s'adresse notamment aux étudiants de BTS souhaitant découvrir
la conception d'une base de données NoSQL et son intégration dans
une application Java.

Le code source du projet Spring Boot est disponible sur GitHub.
Les documents techniques complémentaires permettent d'approfondir
les différents aspects de l'implémentation.

## 2. Modèle de données

La base de données ECA repose sur MongoDB. Elle est organisée autour de cinq collections principales :

| Collection      | Description                                                                                                            |
|-----------------|------------------------------------------------------------------------------------------------------------------------|
| `collaborators` | Informations relatives aux collaborateurs : identité, coordonnées, agence de rattachement et préférences personnelles. |
| `agencies`      | Informations relatives aux agences Alltech.                                                                            |
| `tools`         | Catalogue des outils officiels mis à disposition des collaborateurs.                                                   |
| `notifications` | Notifications destinées aux collaborateurs.                                                                            |
| `audit_logs`    | Historique des événements et opérations à tracer dans l'application.                                                   |

### Principes de modélisation

Le modèle s'appuie principalement sur la collection `collaborators`, qui centralise les informations propres à chaque
collaborateur.

Certains éléments sont directement intégrés dans le document du collaborateur sous forme de sous-documents :

- **Tags** : informations complémentaires associées au profil du collaborateur.
- **Tool preferences** : préférences personnelles concernant l'affichage et l'ordre des outils officiels.
- **Personal tools** : outils personnels ajoutés directement par le collaborateur.

Les outils officiels sont définis dans un catalogue commun (`tools`). Chaque collaborateur peut ensuite personnaliser
leur visibilité et leur position dans son espace personnel, sans modifier le catalogue partagé.

L'identifiant du collaborateur correspond à son identifiant Active Directory. Le rattachement à une agence est effectué
à l'aide de son code d'agence (`agencyCode`). La synchronisation avec Active Directory et l'intégration avec Keycloak ne
font toutefois pas partie du périmètre actuel.

### Schéma de la base de données

![Schéma de la base de données ECA](images/complete_schema.png)

## 3. Initialisation de la base de données

La création et l'initialisation de la base de données ECA sont gérées à l'aide de **Liquibase**.

Liquibase permet de décrire les différentes opérations nécessaires à la mise en place de la base de données sous forme
de *changesets*. Ces opérations sont exécutées dans un ordre défini et leur historique est conservé afin de suivre les
modifications appliquées.

L'initialisation comprend notamment :

- La création des cinq collections MongoDB.
- La création des index nécessaires aux recherches et à l'accès aux données.
- L'insertion des données de référence utilisées par l'application.

Les opérations sont organisées dans des fichiers de configuration et de migration Liquibase, ce qui permet de reproduire
l'initialisation de la base de données.

Les scripts PowerShell fournis dans le projet facilitent également certaines opérations de gestion de la base de
données.

Pour consulter le détail de l'organisation des fichiers, des changesets et des scripts disponibles, se reporter aux
documents suivants :

- [Documentation de l'initialisation de la base de données](implementation/initialisation-bdd.md).
- [Documentation des scripts de gestion de la base de données](implementation/scripts-bdd.md).

## 4. Projet Spring Boot

Le projet Spring Boot accompagne la base de données ECA. Il fournit la structure applicative permettant de manipuler les
données MongoDB et de mettre à disposition les fonctionnalités de l'application à travers une API REST.

### Technologies utilisées

| Technologie         | Rôle                                                           |
|---------------------|----------------------------------------------------------------|
| Java 21             | Langage de programmation                                       |
| Spring Boot 4.2.0   | Framework de développement de l'application                    |
| Maven               | Gestion des dépendances et construction du projet              |
| MongoDB             | Stockage des données                                           |
| Spring Data MongoDB | Accès aux données MongoDB                                      |
| Liquibase           | Initialisation et gestion des évolutions de la base de données |

### Organisation du projet

Le code source est organisé en plusieurs couches afin de séparer les responsabilités :

- **Models** : représentent les données manipulées par l'application.
- **Repositories** : assurent l'accès aux collections MongoDB.
- **Services** : regroupent la logique métier.
- **Controllers** : exposent les fonctionnalités à travers les endpoints de l'API REST.
- **DTOs et mappers** : définissent les données échangées par l'API et leur conversion.

Le projet contient également les fichiers Liquibase nécessaires à l'initialisation de la base de données.

### API REST

Une API REST permet aux autres parties de l'application de consulter et de modifier les données à travers des endpoints
HTTP.

Le projet comprend notamment des endpoints permettant de consulter les agences et les outils, ainsi que de consulter et
de gérer les informations et préférences des collaborateurs.

Pour retrouver la liste complète des endpoints, leurs paramètres, les formats de requête et de réponse ainsi que leur
comportement, consulter la documentation de référence de l'API.

Le code source du projet est disponible sur GitHub.

## 5. Ressources et livrables

Le projet ECA s'accompagne de plusieurs ressources permettant de comprendre son fonctionnement et d'étudier son
implémentation.

| Ressource                                                                     | Contenu                                                                                        |
|-------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------|
| [Schéma complet de la base de données](images/complete_schema.png)            | Structure des collections, champs, types et relations.                                         |
| [Schéma simplifié de la base de données](images/simplified_schema.png)        | Vue d'ensemble des collections et de leur organisation.                                        |
| [Documentation de l'ancienne architecture](archive/architecture-technique.md) | Documentation de la conception technique du modèle de données initial.                         |
| [Documentation de modélisation](architecture/modelisation-bdd.md)             | Description détaillée des collections, modèles, champs, types et règles de validation.         |
| [Documentation de la refonte](architecture/architecture-bdd.md)               | Explication des choix de conception et des décisions ayant conduit à la nouvelle architecture. |
| [Documentation d'initialisation](implementation/initialisation-bdd.md)        | Présentation de l'initialisation MongoDB avec Liquibase.                                       |
| [Documentation des scripts](implementation/scripts-bdd.md)                    | Présentation des scripts utilisés pour gérer la base de données.                               |
| [Référence de l'API](api/reference-api.md)                                    | Liste des endpoints, paramètres et formats d'échange.                                          |
| [Projet Spring Boot](https://github.com/EmilianCoada-Alltech/eca-backend)     | Code source de l'application et implémentation technique.                                      |

Ces ressources peuvent être consultées indépendamment, mais elles sont complémentaires : le schéma présente la structure
des données, Liquibase permet de la mettre en place et le projet Spring Boot fournit les composants nécessaires pour
exploiter ces données.

## 6. Points restant à préciser et limites actuelles

Le socle technique et les principales fonctionnalités prévues dans le cadre de cette première livraison sont en place.
Certains éléments nécessitent toutefois encore des décisions ou des précisions de la part d'Alltech.

| Sujet                         | État actuel                                                                                                                                                                                           |
|-------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Journalisation (AuditLog)** | La collection et le modèle `AuditLog` existent. En revanche, les événements à enregistrer, les règles de génération et le fonctionnement complet de la journalisation restent à définir avec Fabrice. |
| **Notifications**             | Le modèle et le repository sont présents, mais l'API et le fonctionnement complet des notifications ne sont pas encore implémentés.                                                                   |
| **Authentification**          | L'intégration avec Active Directory et Keycloak n'est pas incluse dans le périmètre actuel.                                                                                                           |
| **Règles métier**             | Certaines règles de fonctionnement doivent encore être confirmées et validées par Alltech avant de pouvoir être considérées comme définitives.                                                        |

Ces points ne remettent pas en cause le socle livré. Ils identifient les sujets qui pourront être précisés ou développés
dans une prochaine étape du projet.



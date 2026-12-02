# Refonte de la base de données — ECA

**Projet :** ECA — Espace Collaborateur Alltech  
**Document :** Décisions de conception et refonte de la base de données  
**Statut :** Architecture cible simplifiée — à faire évoluer selon les validations métier

## 1. Objectif et contexte du redesign

### 1.1 Objectif

Ce document présente les décisions de conception prises dans le cadre de la simplification de la base de données du
projet ECA.

Il explique les raisons de l'évolution du modèle initial vers une architecture MongoDB davantage orientée documents,
ainsi que les principaux choix retenus pour organiser les données.

Il complète le document `modelisation-bdd.md`, qui constitue la référence détaillée pour la structure des collections,
les
attributs, les objets embarqués et les règles de validation.

### 1.2 Contexte

La première conception de la base de données reposait sur plusieurs collections indépendantes organisées par domaine
fonctionnel.

Elle prévoyait notamment des référentiels distincts pour les professions, les compétences, les niveaux d'expérience, les
rôles et les catégories d'outils, ainsi que plusieurs collections dédiées aux associations entre ces données.

Cette organisation entraînait une multiplication des collections et des références entre documents pour représenter les
informations d'un même collaborateur.

À la suite des échanges de conception du 27 novembre 2026, une approche plus simple a été retenue.

Le nouveau modèle privilégie le regroupement des informations propres à un collaborateur dans un document central, tout
en conservant des collections indépendantes pour les données partagées ou gérées séparément.

### 1.3 Objectifs de la simplification

La refonte poursuit plusieurs objectifs :

- **Réduire la complexité du modèle** en limitant le nombre de collections et les associations inutiles.
- **Centraliser les informations collaborateurs** dans un document largement autonome.
- **Privilégier les objets embarqués** lorsque les données appartiennent directement à un collaborateur.
- **Conserver des collections indépendantes** pour les données partagées entre plusieurs collaborateurs ou gérées de
  manière centralisée.
- **Faciliter les opérations de lecture et de mise à jour** des profils.
- **Préparer l'évolution du backend** sans imposer prématurément une structure trop complexe.
- **Éviter de dupliquer les informations** déjà disponibles dans les collections de référence.

### 1.4 Périmètre

Cette refonte concerne principalement la structure de la base MongoDB et la manière dont les données sont organisées.

Elle ne définit pas à elle seule :

- Les fonctionnalités détaillées de l'application.
- Les règles complètes de gestion des profils et des notifications.
- Les mécanismes de synchronisation avec Active Directory.
- L'authentification et la gestion des habilitations via Keycloak.
- Les contrats de l'API REST.

Ces sujets sont traités dans les documents techniques ou fonctionnels correspondants.

## 2. Principes de la nouvelle architecture documentaire

### 2.1 Une architecture orientée documents

La nouvelle conception exploite le modèle documentaire de MongoDB en regroupant les informations qui appartiennent
naturellement à un même ensemble fonctionnel.

Plutôt que de multiplier les collections et les associations entre documents, les données fréquemment consultées ou
modifiées ensemble sont intégrées dans un même document lorsque cela est pertinent.

Cette approche permet de limiter les références entre collections et de simplifier la récupération des informations.

### 2.2 Le collaborateur comme document central

Le document `Collaborator` constitue le point central de la nouvelle architecture.

Il regroupe les informations propres à un collaborateur, notamment :

- Ses informations d'identification et de contact.
- Son agence de rattachement, identifiée par `agencyCode`.
- Sa présentation et sa photo.
- L'état d'avancement de son onboarding.
- Ses tags professionnels et fonctionnels.
- Son accès à l'ensemble du catalogue officiel et ses préférences individuelles d'affichage et d'organisation.
- Ses outils personnels.

Un collaborateur peut ainsi être consulté avec l'essentiel des informations nécessaires à la présentation de son profil,
sans devoir reconstituer celui-ci à partir de nombreuses collections.

Les collaborateurs sont destinés à apparaître dans l'annuaire dès la création de leur compte Active Directory,
indépendamment de l'état d'avancement de leur onboarding.

### 2.3 Utilisation des objets embarqués

Les informations directement liées au profil d'un collaborateur sont stockées sous forme d'objets embarqués dans son
document.

Trois structures principales sont retenues :

- **Tag** : représente une information professionnelle ou fonctionnelle sous la forme d'un type et d'une valeur.
- **ToolPreference** : conserve les préférences individuelles d'affichage d'un outil officiel, notamment sa visibilité
  et sa position.
- **PersonalTool** : représente un outil personnel ajouté par le collaborateur.

Ces objets ne possèdent pas de collection indépendante. Leur cycle de vie est lié à celui du document `Collaborator`.

Cette organisation évite de créer des collections supplémentaires pour des informations qui n'ont pas besoin d'être
gérées indépendamment.

### 2.4 Conservation de collections indépendantes

Certaines données restent stockées dans des collections séparées, car elles sont partagées, centralisées ou possèdent
leur propre cycle de gestion.

La nouvelle architecture conserve les collections suivantes :

- **`agencies`** : informations relatives aux agences Alltech.
- **`tools`** : catalogue officiel des outils internes, géré centralement.
- **`notifications`** : notifications individuelles destinées aux collaborateurs.
- **`audit_logs`** : collection destinée à accueillir les entrées de journalisation. Son périmètre fonctionnel et les
  règles de génération des événements restent à définir.

La collection `collaborators` complète cet ensemble et constitue le document central de l'application.

### 2.5 Références logiques entre documents

Les relations nécessaires entre les collections indépendantes sont conservées sous forme d'identifiants.

Les principales références sont :

- `Collaborator.agencyCode` vers une agence de la collection `agencies`.
- `ToolPreference.toolId` vers un outil officiel de la collection `tools`.
- `Notification.collaboratorId` vers le collaborateur destinataire dans `collaborators`.
- `AuditLog.entityType` et `AuditLog.entityId` pour permettre d'identifier l'entité concernée par une éventuelle entrée
  de journalisation.

Ces références ne constituent pas des clés étrangères. Leur cohérence devra être contrôlée par la logique applicative.

### 2.6 Gestion externe des rôles et habilitations

Les rôles et les habilitations ne sont plus gérés par des collections propres à ECA.

Leur gestion reste assurée par les mécanismes externes de l'environnement Alltech, notamment Active Directory et
Keycloak.

En conséquence :

- Aucune collection `roles` n'est conservée dans la nouvelle architecture.
- Aucun champ `roleIds` n'est stocké dans le document `Collaborator`.
- ECA ne doit pas devenir un référentiel parallèle des habilitations.

L'intégration avec ces mécanismes externes relève d'une étape ultérieure du développement.

### 2.7 Réduction des collections et des associations

La nouvelle architecture supprime les collections de référence et d'association qui ne sont plus nécessaires au modèle
retenu.

Les professions, compétences, expertises, clients et missions sont désormais représentés au moyen du système unifié de
tags intégré au document `Collaborator`, selon les besoins identifiés lors de la refonte.

Les collections d'association utilisées dans la conception initiale ne sont donc pas conservées.

Cette simplification réduit le nombre de documents à consulter pour récupérer les informations d'un collaborateur et
limite la complexité des relations entre collections.

## 3. Comparaison entre l'ancien et le nouveau modèle

### 3.1 Évolution générale

La conception initiale reposait sur une organisation fortement normalisée, avec dix-sept collections indépendantes
réparties entre les différents domaines fonctionnels.

La nouvelle conception réduit cette structure à cinq collections principales et privilégie l'intégration des données
directement liées aux collaborateurs.

L'objectif n'est pas de supprimer toute séparation entre les données, mais de conserver des collections indépendantes
uniquement lorsque leur autonomie présente un intérêt fonctionnel.

### 3.2 Comparaison des structures

| Aspect                    | Ancienne conception                             | Nouvelle conception                                                   |
|---------------------------|-------------------------------------------------|-----------------------------------------------------------------------|
| Organisation générale     | Modèle réparti sur de nombreuses collections    | Modèle orienté documents                                              |
| Collaborateurs            | Document avec de nombreuses références externes | Document central regroupant les informations propres au collaborateur |
| Professions               | Collection `professions`                        | Tags intégrés au collaborateur                                        |
| Catégories de professions | Collection `profession_categories`              | Non conservées comme collections indépendantes                        |
| Compétences               | Référentiel `competences` et associations       | Tags intégrés au collaborateur                                        |
| Domaines                  | Collection `domains`                            | Non conservés comme collections indépendantes                         |
| Niveaux d'expérience      | Collection `experience_levels`                  | Non conservés dans le nouveau modèle                                  |
| Rôles                     | Collection `roles` et références `roleIds`      | Gestion externe à ECA                                                 |
| Clients et missions       | Collections indépendantes et associations       | Tags intégrés au collaborateur                                        |
| Outils officiels          | Collection `tools` avec catégories              | Collection `tools` simplifiée                                         |
| Outils personnels         | Non définis dans le modèle initial              | Objets embarqués dans `Collaborator`                                  |
| Préférences d'affichage   | Non définies dans le modèle initial             | Objets `ToolPreference` embarqués                                     |
| Notifications             | Collection indépendante                         | Collection indépendante                                               |
| Journalisation            | Collection indépendante                         | Collection indépendante                                               |

### 3.3 Collections supprimées

Les collections suivantes ne font plus partie de la nouvelle architecture :

- `professions`
- `profession_categories`
- `experience_levels`
- `roles`
- `competences`
- `domains`
- `competence_domains`
- `profession_competences`
- `clients`
- `missions`
- `collaborator_missions`
- `tool_categories`

Leurs anciennes responsabilités sont soit intégrées au document `Collaborator` sous forme de tags, soit prises en charge
par des mécanismes externes, soit retirées du périmètre actuel.

### 3.4 Collections conservées

La nouvelle architecture repose sur les cinq collections suivantes :

| Collection      | Responsabilité                                                              |
|-----------------|-----------------------------------------------------------------------------|
| `collaborators` | Profils collaborateurs et informations associées                            |
| `agencies`      | Informations relatives aux agences Alltech                                  |
| `tools`         | Catalogue officiel des outils internes                                      |
| `notifications` | Notifications individuelles destinées aux collaborateurs                    |
| `audit_logs`    | Collection prévue pour la journalisation, dont le périmètre reste à définir |

Les collections `agencies`, `tools`, `notifications` et `audit_logs` restent indépendantes du document `Collaborator`.

### 3.5 Bénéfices attendus

Cette évolution doit permettre :

- De réduire le nombre de collections et les associations entre documents.
- De récupérer les informations d'un collaborateur avec moins d'opérations de lecture.
- De simplifier la création et la mise à jour des profils.
- De limiter la duplication des informations.
- De rendre le modèle plus lisible et plus facile à faire évoluer.
- De conserver une séparation claire pour les données partagées et les fonctionnalités transversales.

Ces bénéfices constituent les objectifs de conception de la nouvelle architecture. Leur impact sur les performances et
les usages devra être évalué à mesure que l'API et les fonctionnalités seront développées.

## 4. Décisions structurantes et justifications

Cette section présente les principaux choix retenus lors de la refonte et les raisons qui motivent la nouvelle
organisation des données.

### 4.1 Utiliser l'identifiant Active Directory comme identifiant du collaborateur

**Décision**

L'identifiant Active Directory du collaborateur est utilisé directement comme identifiant MongoDB (`_id`).

**Justification**

- Éviter la création d'un identifiant ECA supplémentaire.
- Faciliter le rapprochement entre les informations provenant d'Active Directory et les documents collaborateurs.
- Garantir une identification cohérente du collaborateur dans le périmètre ECA.

### 4.2 Utiliser un système unifié de tags

**Décision**

Les professions, compétences, expertises, clients et missions identifiés dans le modèle initial sont représentés par un
système de tags embarqué dans `Collaborator`.

Chaque tag repose sur deux informations : un type et une valeur.

**Justification**

- Éviter de multiplier les référentiels et les collections d'association.
- Permettre de regrouper plusieurs types d'informations professionnelles dans une structure commune.
- Faciliter l'évolution des informations associées au profil.

La nomenclature définitive des types de tags reste à confirmer avec Alltech.

### 4.3 Conserver les agences dans une collection indépendante

**Décision**

Les agences sont stockées dans la collection `agencies`. Le collaborateur conserve uniquement une référence métier
`agencyCode`.

**Justification**

- Plusieurs collaborateurs peuvent être rattachés à une même agence.
- Les informations relatives aux agences peuvent être réutilisées par d'autres fonctionnalités ou applications.
- Les données d'une agence ne doivent pas être dupliquées dans chaque profil collaborateur.

L'identifiant métier retenu pour une agence repose sur le nom de sa ville, en majuscules. Cette convention devra rester
cohérente avec les données de référence utilisées par Alltech.

### 4.4 Séparer le catalogue officiel des outils des préférences individuelles

**Décision**

Les outils officiels sont conservés dans la collection `tools` et constituent un catalogue commun à tous les
collaborateurs. Chaque collaborateur dispose de l'ensemble de ce catalogue.

Ses préférences individuelles sont intégrées dans `Collaborator` au moyen de `ToolPreference`, afin de gérer la
visibilité
et l'organisation des outils dans son espace personnel.

Les outils personnels sont également embarqués dans le document collaborateur sous la forme de `PersonalTool`.

**Justification**

- Centraliser les informations officielles d'un outil.
- Éviter de dupliquer sa description et son URL dans chaque profil.
- Permettre à chaque collaborateur de gérer ses préférences d'affichage indépendamment.
- Distinguer clairement les outils officiels des outils personnels.

### 4.5 Conserver les notifications dans une collection indépendante

**Décision**

Les notifications restent stockées dans `notifications`, chaque document étant destiné à un collaborateur.

**Justification**

- Une notification possède son propre cycle de vie.
- Un collaborateur peut recevoir plusieurs notifications.
- Les notifications peuvent être consultées et mises à jour indépendamment du profil.
- Leur stockage séparé évite d'alourdir le document `Collaborator` avec un historique de notifications.

### 4.6 Prévoir une collection indépendante pour la journalisation

**Décision**

La collection `audit_logs` est prévue pour accueillir les entrées de journalisation.

Chaque entrée pourra identifier génériquement l'entité concernée et contenir les informations relatives à la
modification.

**Justification**

- Séparer les données métier de leur historique de modification.
- Permettre de conserver plusieurs événements pour une même entité.
- Éviter de faire grossir les documents métier avec un historique intégré.

Les événements à tracer, les règles de conservation et les modalités de génération des journaux restent à définir.

### 4.7 Maintenir la gestion des rôles à l'extérieur d'ECA

**Décision**

Les rôles et les habilitations restent gérés par les mécanismes externes de l'environnement Alltech, notamment Active
Directory et Keycloak.

**Justification**

- Éviter de maintenir un référentiel parallèle des rôles dans ECA.
- Respecter la séparation entre les données du profil collaborateur et la gestion des autorisations.
- Limiter le périmètre fonctionnel du backend ECA.

L'intégration technique avec ces mécanismes externes n'est pas comprise dans le socle actuel.

## 5. Points restant à confirmer et évolutions possibles

La nouvelle architecture constitue une base simplifiée pour le développement du backend ECA. Certains choix fonctionnels
et techniques restent néanmoins à préciser avec les interlocuteurs Alltech.

Cette section regroupe les principaux sujets susceptibles d'entraîner des évolutions du modèle.

### 5.1 Nomenclature des tags

La structure `Tag` repose actuellement sur deux attributs : `type` et `value`.

Les points suivants restent à confirmer :

- La liste définitive des types de tags autorisés.
- Les règles de nommage et de normalisation des valeurs.
- La distinction éventuelle entre professions, compétences, expertises, clients et missions.
- Les règles de recherche et de filtrage à appliquer aux différents types de tags.

La structure actuelle volontairement générique pourra être enrichie si les besoins fonctionnels le nécessitent.

### 5.2 Intégration avec Active Directory

L'identifiant Active Directory est retenu comme identifiant du document `Collaborator`.

Plusieurs aspects de l'intégration restent à définir :

- L'attribut AD faisant autorité pour identifier un collaborateur.
- Les informations à synchroniser automatiquement.
- La fréquence et le mécanisme de synchronisation.
- La gestion des modifications et des départs de collaborateurs.
- La gestion des éventuelles erreurs de synchronisation.

### 5.3 Gestion des agences

La collection `agencies` utilise un identifiant métier basé sur la ville de l'agence.

Il reste à confirmer :

- La correspondance avec le référentiel officiel des agences Alltech.
- La stabilité des identifiants métier.
- Les règles applicables en cas de changement de nom ou de localisation d'une agence.
- Les éventuels besoins de réutilisation de ces données par d'autres applications.

### 5.4 Gestion du catalogue des outils

Le catalogue officiel est indépendant des préférences individuelles des collaborateurs.

Les éléments suivants pourront être précisés :

- Les modalités de création, de modification et de suppression des outils officiels.
- Les responsabilités de gestion du catalogue.
- Le comportement des préférences d'un collaborateur lorsqu'un outil est supprimé du catalogue.
- Les éventuelles règles de validation des URL.

### 5.5 Notifications

La collection `notifications` est prévue pour les notifications individuelles.

Les règles suivantes restent à définir :

- Les événements qui déclenchent une notification.
- Les catégories de notifications autorisées.
- Les modalités de création et de consultation.
- Les règles de conservation et de suppression.
- L'éventuel besoin de notifications globales à l'application.

### 5.6 Journalisation

La collection `audit_logs` constitue le support prévu pour la traçabilité des modifications.

Les points suivants nécessitent une définition fonctionnelle et technique :

- Les entités et opérations devant être journalisées.
- Les informations à conserver pour chaque modification.
- La représentation des anciennes et nouvelles valeurs.
- L'identification de l'auteur d'une modification.
- Les règles de conservation et d'accès aux journaux.
- Le mécanisme de génération automatique des entrées d'audit.

### 5.7 Évolutions possibles

La nouvelle architecture pourra évoluer en fonction des besoins confirmés et de l'utilisation réelle de l'application.

Toute évolution devra être évaluée selon plusieurs critères :

- La nécessité de créer une nouvelle collection indépendante.
- La pertinence d'intégrer les informations sous forme d'objets embarqués.
- La fréquence de consultation et de modification des données.
- Le besoin éventuel de partager ces informations entre plusieurs applications.
- Les conséquences sur les performances et la maintenance.

Une nouvelle collection ou une relation supplémentaire ne devra être introduite que lorsqu'un besoin fonctionnel ou
technique le justifie.

### 5.8 Principe de validation

Les choix décrits dans ce document représentent les décisions de conception retenues pour la nouvelle architecture.

Les règles métier qui ne sont pas encore confirmées ne doivent pas être considérées comme définitives.

La conception détaillée de la base de données, les modèles Java et les scripts d'initialisation devront rester cohérents
avec les décisions validées et être mis à jour en cas d'évolution.




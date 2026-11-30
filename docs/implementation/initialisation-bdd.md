## 1. Objectif et principe

Ce document décrit le mécanisme d'initialisation de la base de données MongoDB du projet ECA Backend à l'aide de
Liquibase.

L'objectif est de disposer d'un mécanisme versionné et reproductible permettant de créer les collections, de définir les
index et de charger les données initiales nécessaires au fonctionnement et à la démonstration de l'application.

Plutôt que de créer manuellement les collections et les index depuis MongoDB Compass ou directement dans le code
applicatif, leur définition est centralisée dans des fichiers de changelog Liquibase.

Chaque modification de la base de données est représentée par un changeset identifié et suivi par Liquibase. Cela permet
de conserver un historique des changements appliqués et de maîtriser les évolutions successives de la base.

### 1.1 Responsabilités de Liquibase

Dans le projet ECA Backend, Liquibase est utilisé pour :

- Décrire la structure initiale de la base de données.
- Créer les collections MongoDB nécessaires à l'application.
- Créer les index destinés à faciliter les principales opérations de recherche et de consultation.
- Charger les données initiales et les données de démonstration.
- Conserver l'historique des modifications appliquées.
- Éviter de réexécuter les changesets déjà appliqués.
- Permettre l'évolution progressive de la base de données.

Le périmètre actuellement défini dans les changelogs comprend :

- La création de 5 collections métier : `collaborators`, `agencies`, `tools`, `notifications` et `audit_logs`.
- La création de 8 index répartis sur les collections concernées.
- Le chargement des données initiales dans 4 collections : agences, outils, collaborateurs et notifications.
- Un total de 17 changesets répartis entre la création des collections, la création des index et l'insertion des
  données.

Les données de démonstration permettent notamment de disposer de profils collaborateurs fictifs et de données de
référence pour illustrer le fonctionnement de la nouvelle modélisation documentaire.

Les évolutions ultérieures de la structure, des index et des données pourront être ajoutées dans de nouveaux changesets.

### 1.2 Principe de fonctionnement

Au démarrage de l'application, un composant dédié initialise Liquibase et lui transmet le changelog principal.

Liquibase compare les changesets déclarés dans ce fichier avec ceux déjà enregistrés dans sa base de suivi. Seuls les
changesets qui n'ont pas encore été exécutés sont appliqués.

L'initialisation actuelle suit l'ordre défini dans les changelogs :

1. Création des 5 collections MongoDB.
2. Création des 8 index.
3. Chargement des données initiales et de démonstration.

Cette organisation garantit que les collections et leurs index sont définis avant l'insertion des données.

Cette approche permet de conserver une trace des évolutions de la base de données et de rendre les initialisations
successives reproductibles.

## 2. Dépendance et configuration de Liquibase

### 2.1 Dépendance Maven

Le projet utilise l'extension Liquibase dédiée à MongoDB :

- **Dépendance :** `org.liquibase.ext:liquibase-mongodb`
- **Version :** `5.0.4`

Cette extension permet à Liquibase d'interagir directement avec MongoDB et d'exécuter des opérations adaptées à une base
de données documentaire.

Liquibase Core est également fourni de manière transitive par cette dépendance.

Le starter Spring Boot Liquibase classique n'est pas utilisé. L'initialisation est réalisée par une configuration Java
dédiée, afin de contrôler explicitement la création et l'exécution de l'instance Liquibase avec la connexion MongoDB.

### 2.2 Configuration de la connexion MongoDB

La connexion à MongoDB et l'activation de Liquibase sont définies dans les fichiers de configuration Spring Boot.

La propriété `spring.mongodb.uri` définit le serveur MongoDB et la base de données utilisée par l'application.

La propriété `eca.liquibase.enabled` permet d'activer ou de désactiver le mécanisme d'initialisation.

Les bases de données utilisées dans le projet sont séparées selon leur objectif :

| Base de données      | Utilisation                                          |
|----------------------|------------------------------------------------------|
| `eca`                | Base principale de développement                     |
| `eca_test`           | Base dédiée aux tests et aux vérifications manuelles |
| `eca_automated_test` | Base isolée pour les tests automatisés               |

Cette séparation permet d'éviter que les opérations de test automatisées ne modifient les données utilisées pour les
vérifications manuelles ou celles de la base principale.

L'activation de Liquibase doit être configurée explicitement pour chaque environnement afin de garantir que les
migrations sont exécutées uniquement sur la base attendue.

### 2.3 Configuration Java

La classe `LiquibaseConfiguration` assure l'initialisation de Liquibase au démarrage de l'application.

Elle utilise un composant Spring `ApplicationRunner`, exécuté lors du démarrage du contexte applicatif.

Le mécanisme repose sur les étapes suivantes :

1. Vérification de la propriété `eca.liquibase.enabled`.
2. Récupération de l'URI MongoDB configurée dans `spring.mongodb.uri`.
3. Création d'une connexion Liquibase à l'aide de `DatabaseFactory`.
4. Chargement du changelog principal avec `ClassLoaderResourceAccessor`.
5. Création de l'instance `Liquibase`.
6. Exécution de `liquibase.update("")` pour appliquer les changesets qui n'ont pas encore été exécutés.

La connexion à la base de données est ouverte à partir de l'URI MongoDB :

    DatabaseFactory.getInstance().openDatabase(mongoUri, null, null, null, null)

Le changelog principal utilisé est :

    db/changelog/db.changelog-master.xml

L'initialisation est conditionnée par la propriété `eca.liquibase.enabled=true`. Lorsque cette propriété est désactivée,
le mécanisme d'initialisation Liquibase n'est pas exécuté.

## 3. Organisation des fichiers de changelog

Les fichiers Liquibase sont regroupés dans le répertoire `../../src/main/resources/db/changelog`.

L'organisation repose sur une séparation entre les changements structurels de la base de données et le chargement des
données initiales.

### 3.1 Organisation des répertoires

La structure actuelle est la suivante :

    src/main/resources/
    └── db/
        └── changelog/
            ├── db.changelog-master.xml
            ├── db.changelog-structure.xml
            ├── db.changelog-seed.xml
            ├── changes/
            │   ├── 001-create-collections.xml
            │   └── 002-create-indexes.xml
            └── data/
                ├── 001-insert-agencies.xml
                ├── 002-insert-tools.xml
                ├── 003-insert-collaborators.xml
                └── 004-insert-notifications.xml

Le répertoire `changes/` contient les fichiers décrivant la structure de la base de données :

- `001-create-collections.xml` : création des cinq collections MongoDB.
- `002-create-indexes.xml` : création des huit index définis pour les collections concernées.

Le répertoire `data/` contient les fichiers de chargement des données initiales et de démonstration :

- `001-insert-agencies.xml` : insertion des agences.
- `002-insert-tools.xml` : insertion des outils du catalogue officiel.
- `003-insert-collaborators.xml` : insertion des collaborateurs de démonstration.
- `004-insert-notifications.xml` : insertion d'une notification de démonstration.

Les deux fichiers intermédiaires `db.changelog-structure.xml` et `db.changelog-seed.xml` regroupent respectivement les
références vers les changements structurels et les fichiers de données.

### 3.2 Organisation des changesets

Les changesets suivent une numérotation séquentielle et possèdent des identifiants uniques dans les changelogs.

| Plage d'identifiants | Type de migration | Contenu                                             |
|----------------------|-------------------|-----------------------------------------------------|
| `001–005`            | Structure         | Création des cinq collections MongoDB               |
| `006–013`            | Index             | Création des huit index                             |
| `014–017`            | Données           | Insertion des données initiales et de démonstration |

Cette numérotation permet de distinguer les différentes opérations d'initialisation et de suivre leur exécution dans
Liquibase.

### 3.3 Changelog principal

Le fichier `db.changelog-master.xml` constitue le point d'entrée de Liquibase.

Il référence deux changelogs intermédiaires :

- `db.changelog-structure.xml`
- `db.changelog-seed.xml`

Le premier regroupe les changements structurels, tandis que le second regroupe les fichiers d'insertion des données.

L'ordre de déclaration dans le changelog principal détermine l'ordre d'exécution :

1. Chargement du changelog structurel : création des collections, puis des index.
2. Chargement du changelog des données : insertion des agences, des outils, des collaborateurs et des notifications.

Cette organisation centralise les migrations tout en conservant une séparation claire entre la structure de la base de
données et son contenu.

## 4. Contenu des changelogs

### 4.1 Changelog principal

Le fichier `db.changelog-master.xml` constitue le point d'entrée de Liquibase.

Il référence les deux changelogs intermédiaires :

- `db.changelog-structure.xml` : regroupe la création des collections et des index.
- `db.changelog-seed.xml` : regroupe les fichiers d'insertion des données initiales.

Les migrations sont exécutées dans l'ordre suivant :

1. Création des collections MongoDB.
2. Création des index.
3. Insertion des données initiales et de démonstration.

Cette organisation permet de centraliser les migrations tout en séparant les opérations structurelles du chargement des
données.

### 4.2 Création des collections

Le fichier `changes/001-create-collections.xml` contient les instructions de création des cinq collections métier de la
base de données ECA.

Chaque collection est créée au moyen d'un changeset Liquibase utilisant l'opération MongoDB `mongodb:createCollection`.

Les cinq changesets sont les suivants :

| Changeset                  | Collection      | Rôle                                                                   |
|----------------------------|-----------------|------------------------------------------------------------------------|
| `001-create-collaborators` | `collaborators` | Stockage des profils collaborateurs et de leurs informations intégrées |
| `002-create-agencies`      | `agencies`      | Stockage des agences et de leurs informations géographiques            |
| `003-create-tools`         | `tools`         | Catalogue officiel des outils                                          |
| `004-create-audit-logs`    | `audit_logs`    | Stockage des événements de traçabilité                                 |
| `005-create-notifications` | `notifications` | Stockage des notifications destinées aux collaborateurs                |

La collection `collaborators` contient également plusieurs structures intégrées directement dans les documents,
notamment les tags, les préférences d'outils et les outils personnels.

Ces structures intégrées ne nécessitent donc pas de collections MongoDB distinctes.

### 4.3 Chargement des données initiales

Le changelog `db.changelog-seed.xml` référence les quatre fichiers d'insertion présents dans le répertoire `data/`.

Ces fichiers utilisent l'opération MongoDB `mongodb:insertMany` pour charger les données initiales.

Les changesets sont les suivants :

| Changeset                  | Collection      | Contenu                              |
|----------------------------|-----------------|--------------------------------------|
| `014-insert-agencies`      | `agencies`      | Cinq agences de démonstration        |
| `015-insert-tools`         | `tools`         | Trois outils du catalogue officiel   |
| `016-insert-collaborators` | `collaborators` | Seize profils collaborateurs fictifs |
| `017-insert-notifications` | `notifications` | Une notification de démonstration    |

Les données des collaborateurs illustrent notamment la nouvelle modélisation documentaire :

- Les informations personnelles et professionnelles du collaborateur.
- Les tags associés à son profil, tels que les métiers, compétences, clients, missions, expertises et sujets sur
  lesquels il accepte d'être sollicité.
- Les préférences concernant les outils officiels, avec leur visibilité et leur position.
- Les outils personnels, intégrés directement dans le document collaborateur.
- L'état d'avancement de l'onboarding et la présentation personnelle.

Les identifiants des préférences d'outils correspondent aux identifiants des documents présents dans la collection
`tools`.

Les profils et notifications insérés sont des données fictives destinées à la démonstration et aux vérifications du
projet. Ils ne constituent pas des données réelles de collaborateurs ou de clients Alltech.

### 4.4 Création des index

Le fichier `changes/002-create-indexes.xml` contient les instructions de création des huit index MongoDB.

Ces index sont répartis sur trois collections : `collaborators`, `notifications` et `audit_logs`.

Les changesets sont les suivants :

| Changeset                                               | Collection      | Clés de l'index                                 | Nom de l'index                                   |
|---------------------------------------------------------|-----------------|-------------------------------------------------|--------------------------------------------------|
| `006-create-collaborators-first-name-index`             | `collaborators` | `firstName: 1`                                  | `idx_collaborators_first_name`                   |
| `007-create-collaborators-last-name-index`              | `collaborators` | `lastName: 1`                                   | `idx_collaborators_last_name`                    |
| `008-create-collaborators-agency-code-index`            | `collaborators` | `agencyCode: 1`                                 | `idx_collaborators_agency_code`                  |
| `009-create-collaborators-tags-index`                   | `collaborators` | `tags.type: 1`, `tags.value: 1`                 | `idx_collaborators_tags_type_value`              |
| `010-create-notifications-collaborator-read-date-index` | `notifications` | `collaboratorId: 1`, `read: 1`, `createdAt: -1` | `idx_notifications_collaborator_read_created_at` |
| `011-create-audit-logs-entity-index`                    | `audit_logs`    | `entityType: 1`, `entityId: 1`                  | `idx_audit_logs_entity`                          |
| `012-create-audit-logs-changed-at-index`                | `audit_logs`    | `changedAt: -1`                                 | `idx_audit_logs_changed_at`                      |
| `013-create-audit-logs-changed-by-index`                | `audit_logs`    | `changedBy: 1`                                  | `idx_audit_logs_changed_by`                      |

Les index des collaborateurs facilitent les recherches par nom, le filtrage par agence et les recherches combinant le
type et la valeur des tags.

L'index des notifications facilite la récupération des notifications d'un collaborateur, notamment selon leur état de
lecture et leur date de création.

Les index des journaux d'audit facilitent la consultation de l'historique d'une entité, le tri chronologique des
événements et la recherche par auteur de modification.

L'identifiant `_id` de chaque document bénéficie par ailleurs de l'index unique créé automatiquement par MongoDB. Aucun
index supplémentaire sur cet identifiant n'est donc défini dans ce changelog.

Les index sont déclarés dans Liquibase afin que leur création soit suivie et reproductible sur les différentes bases de
données ciblées.

## 5. Suivi des changements par Liquibase

Liquibase conserve un historique des changesets exécutés directement dans la base MongoDB.

Deux collections techniques sont utilisées à cette fin :

- `DATABASECHANGELOG` : conserve l'historique des changesets appliqués, avec leurs identifiants et leurs informations
  d'exécution.
- `DATABASECHANGELOGLOCK` : permet de gérer le verrouillage pendant l'exécution des migrations afin d'éviter plusieurs
  exécutions simultanées.

Lorsqu'un changeset est exécuté avec succès, Liquibase enregistre son exécution dans `DATABASECHANGELOG`.

Lors d'une initialisation ultérieure, Liquibase consulte cet historique pour déterminer les changements restant à
appliquer.

Cette gestion permet notamment :

- D'éviter de réexécuter les changesets déjà appliqués.
- De conserver une trace des migrations exécutées.
- De suivre les évolutions successives de la base de données.
- De poursuivre les évolutions de la base sans rejouer les changements précédents.

L'historique est propre à chaque base de données. Ainsi, les migrations appliquées sur `eca_test` ne sont pas
considérées comme exécutées sur `eca` ou `eca_automated_test`.

## 6. Exécution et vérification de l'initialisation

### 6.1 Exécution au démarrage de l'application

L'initialisation Liquibase est déclenchée automatiquement au démarrage de l'application lorsque la propriété
`eca.liquibase.enabled` est définie à `true`.

Il n'est donc pas nécessaire de lancer manuellement un script SQL ou de créer les collections depuis MongoDB Compass.

L'initialisation définie dans les changelogs comprend trois étapes :

1. Création des cinq collections métier.
2. Création des huit index MongoDB.
3. Chargement des données initiales définies dans les changelogs.

Lors des démarrages suivants, Liquibase consulte son historique et n'exécute que les changesets qui n'ont pas encore été
appliqués.

**Base principale :**

La configuration par défaut cible la base `eca` avec Liquibase désactivé. Les migrations ne sont donc pas exécutées lors
d'un démarrage standard avec cette configuration.

**Environnement de test manuel :**

La base `eca_test` est utilisée pour les vérifications manuelles de l'initialisation, des données et des opérations de
persistance.

**Environnement de test automatisé :**

La base `eca_automated_test` est réservée aux tests automatisés afin d'isoler leurs opérations des données utilisées
pour les vérifications manuelles.

L'activation de Liquibase et le choix de la base doivent être vérifiés avant chaque exécution afin d'éviter toute
modification involontaire d'un autre environnement.

### 6.2 Vérification dans MongoDB Compass

Après l'exécution des migrations sur la base de test appropriée, les résultats peuvent être vérifiés à l'aide de MongoDB
Compass.

La connexion doit pointer vers le serveur MongoDB utilisé par le projet, puis vers la base de données ciblée.

Les vérifications portent sur les éléments suivants :

- Présence des cinq collections métier attendues : `collaborators`, `agencies`, `tools`, `notifications` et
  `audit_logs`.
- Présence des données initiales dans les quatre collections concernées.
- Présence des huit index définis dans le changelog `002-create-indexes.xml`.
- Présence des collections techniques `DATABASECHANGELOG` et `DATABASECHANGELOGLOCK`.
- Absence d'erreur d'initialisation dans les logs de l'application.

Les collections métier doivent correspondre à celles déclarées dans le fichier `001-create-collections.xml`.

Les index peuvent être consultés dans l'onglet dédié de chaque collection dans MongoDB Compass.

La présence des collections techniques permet également de vérifier que Liquibase a initialisé son mécanisme de suivi
des migrations.

### 6.3 Vérification de l'idempotence

L'idempotence du mécanisme a été vérifiée sur une base MongoDB de test dédiée, nommée `liquibase_test`.

Le test a consisté à exécuter deux fois successivement une migration contenant un changeset de création de collection.

**Premier lancement :**

Liquibase a exécuté le changeset et créé la collection `liquibase_probe`.

**Deuxième lancement :**

Liquibase a reconnu que le changeset avait déjà été appliqué et ne l'a pas exécuté une nouvelle fois.

Le résultat affiché était :

- `Run: 0`
- `Previously run: 1`
- `Total: 1`

Ce résultat confirme que Liquibase s'appuie correctement sur son historique pour éviter de réexécuter un changeset déjà
appliqué.

Cette vérification valide le comportement de suivi des migrations et l'opération de création de collection testée avec
MongoDB 9.0.8 et Liquibase MongoDB 5.0.4. Elle ne constitue pas une validation exhaustive de toutes les opérations
proposées par l'extension MongoDB ni de l'ensemble des migrations du projet.

## 7. Conventions pour les évolutions futures

Afin de conserver un historique fiable et cohérent des évolutions de la base de données, les changements futurs doivent
respecter quelques conventions.

### 7.1 Ne pas modifier les changesets déjà exécutés

Une fois qu'un changeset a été appliqué sur une base de données, il ne doit plus être modifié.

Liquibase identifie les changesets déjà exécutés et conserve leur empreinte dans son historique. Modifier un changeset
existant peut entraîner une erreur de validation lors d'une exécution ultérieure.

Toute évolution doit donc être décrite dans un nouveau changeset.

Cette règle s'applique également aux changesets de chargement des données initiales et à ceux qui créent les index.

### 7.2 Ajouter de nouveaux changesets

Les évolutions doivent être ajoutées dans de nouveaux changesets, en respectant l'organisation existante des fichiers de
changelog.

Les identifiants des changesets doivent rester uniques et suivre la numérotation séquentielle déjà utilisée dans le
projet.

Les évolutions peuvent notamment concerner :

- L'ajout de nouvelles collections.
- L'ajout ou la modification de champs dans les documents.
- L'insertion ou la mise à jour de données initiales ou de référence.
- La création de nouveaux index.
- La modification de la structure des documents existants.

Les changements structurels doivent être déclarés dans le répertoire `changes/`, tandis que les insertions de données
initiales doivent être déclarées dans le répertoire `data/`.

Toute modification d'un index déjà créé doit être réalisée au moyen d'un nouveau changeset. Il convient de supprimer
l'ancien index et de créer le nouvel index dans une migration dédiée, sans modifier un changeset déjà exécuté.

### 7.3 Séparer la structure et les données

Les changements concernant la structure de la base de données doivent rester distincts des opérations de chargement des
données.

L'organisation actuelle repose sur deux catégories de fichiers :

- `changes/` : création des collections et des index.
- `data/` : insertion des données initiales et de démonstration.

Cette séparation facilite la maintenance des migrations et permet de faire évoluer indépendamment la structure de la
base et son contenu.

Toute nouvelle donnée initiale doit être ajoutée dans un changeset dédié, en conservant la cohérence des identifiants et
des références entre les collections.

Les nouveaux fichiers de changelog doivent également être référencés dans le fichier intermédiaire approprié
(`db.changelog-structure.xml` ou `db.changelog-seed.xml`) afin d'être pris en compte lors de l'exécution du changelog
principal.

## 8. État actuel et travaux restants

### 8.1 Éléments implémentés

À la date de rédaction de ce document, les éléments suivants sont présents dans le projet :

- Dépendance Liquibase MongoDB intégrée au projet Maven (`org.liquibase.ext:liquibase-mongodb`, version `5.0.4`).
- Configuration Java dédiée à l'initialisation de Liquibase.
- Activation et désactivation du mécanisme via `eca.liquibase.enabled`.
- Organisation des fichiers de changelog autour d'un changelog principal, d'un changelog structurel et d'un changelog de
  données.
- Création des cinq collections métier : `collaborators`, `agencies`, `tools`, `notifications` et `audit_logs`.
- Définition de huit index MongoDB.
- Chargement de données initiales pour les agences, les outils, les collaborateurs et les notifications.
- Présence de 17 changesets dans les changelogs actuels, numérotés de 001 à 017.
- Mise en place du suivi des migrations avec `DATABASECHANGELOG` et `DATABASECHANGELOGLOCK`.
- Vérification expérimentale de l'idempotence sur une base MongoDB de test dédiée.

Les données initiales comprennent actuellement cinq agences, trois outils, seize profils fictifs de collaborateurs et
une notification.

La collection `audit_logs` est créée, mais ne dispose pas encore de données initiales.

### 8.2 Éléments restant à vérifier ou à compléter

Les points suivants restent à traiter avant de considérer l'initialisation comme entièrement validée :

- Vérifier l'exécution complète de tous les changesets sur une base de test dédiée.
- Vérifier que les huit index sont effectivement créés et correspondent aux définitions du changelog.
- Vérifier la cohérence des données initiales avec les modèles Java et les règles de validation de l'application.
- Vérifier le type BSON réellement utilisé pour les dates des données initiales, notamment `createdAt` dans les
  notifications.
- Clarifier la correspondance entre `Collaborator.agencyCode` et l'identifiant `_id` de la collection `agencies`.
- Vérifier la configuration effective des bases `eca`, `eca_test` et `eca_automated_test`, ainsi que l'isolation des
  tests automatisés.
- Vérifier le comportement de l'application lorsque l'initialisation Liquibase échoue.
- Améliorer les messages de journalisation de la configuration Liquibase si nécessaire.
- Confirmer avec Alltech les règles métier et les données de référence qui restent à valider.
- Réévaluer les index lorsque les requêtes de l'API seront définies et implémentées.
- Vérifier que la description de `LiquibaseConfiguration` correspond à son implémentation réelle.

Ces vérifications permettront de confirmer que l'initialisation est cohérente avec les modèles persistants et les
besoins réels de l'application.

Les évolutions ultérieures devront être intégrées au moyen de nouveaux changesets, sans modifier les migrations déjà
appliquées.

## 9. Journalisation et diagnostic

### 9.1 Lecture des logs Liquibase

Lors de l'exécution d'une migration, Liquibase affiche un résumé permettant de suivre les changesets appliqués.

Les principales informations sont :

- `Run` : nombre de changesets exécutés pendant cette opération.
- `Previously run` : nombre de changesets déjà exécutés lors de précédentes initialisations.
- `Total` : nombre total de changesets pris en compte.

Avec les 17 changesets actuellement déclarés, les résultats attendus sont les suivants.

**Premier lancement, sur une base vierge :**

    Run: 17
    Previously run: 0
    Total: 17

**Lancement ultérieur, si tous les changesets ont déjà été appliqués :**

    Run: 0
    Previously run: 17
    Total: 17

Ces informations permettent de vérifier rapidement si Liquibase a exécuté de nouvelles migrations ou si la base était
déjà à jour.

Les résultats réels peuvent varier si certains changesets ont déjà été appliqués ou si de nouveaux changesets ont été
ajoutés depuis.

### 9.2 Diagnostic en cas d'erreur

En cas d'échec de l'initialisation, les premières vérifications à effectuer sont :

- Vérifier que le serveur MongoDB est démarré et accessible.
- Vérifier que l'URI MongoDB configurée dans `spring.mongodb.uri` est correcte.
- Vérifier que la base de données ciblée est bien celle attendue (`eca`, `eca_test` ou `eca_automated_test`).
- Vérifier que le changelog principal et les fichiers référencés sont présents dans les ressources du projet.
- Consulter les logs pour identifier le changeset à l'origine de l'erreur.
- Vérifier l'état des collections techniques `DATABASECHANGELOG` et `DATABASECHANGELOGLOCK`.

Une erreur liée à un changeset déjà exécuté peut notamment provenir d'une modification apportée à un changeset après son
application.

Dans ce cas, il convient de vérifier l'historique Liquibase et de privilégier la création d'un nouveau changeset plutôt
que la modification d'une migration existante.

### 9.3 Gestion du verrouillage

Liquibase utilise la collection `DATABASECHANGELOGLOCK` pour éviter que plusieurs processus exécutent simultanément des
migrations sur la même base.

Si une exécution est interrompue de manière inattendue, il peut être nécessaire de vérifier l'état de ce verrou.

La suppression ou la modification manuelle du verrou ne doit pas être effectuée sans avoir vérifié qu'aucune migration
n'est encore en cours.

Toute intervention doit être réalisée avec précaution afin de ne pas compromettre l'historique des migrations.

## 10. Particularités de l'environnement de test

### 10.1 Séparation des bases de données

Le projet utilise trois bases MongoDB distinctes afin de séparer le développement, les vérifications manuelles et les
tests automatisés.

| Base de données      | Utilisation prévue                                         |
|----------------------|------------------------------------------------------------|
| `eca`                | Base principale de développement                           |
| `eca_test`           | Vérifications manuelles, initialisation et tests ponctuels |
| `eca_automated_test` | Environnement dédié aux tests automatisés                  |

Cette séparation permet d'éviter que les opérations de test modifient les données utilisées pour le développement ou les
vérifications manuelles.

Chaque base possède son propre historique Liquibase. Les changesets appliqués sur une base ne sont pas automatiquement
considérés comme exécutés sur les autres.

### 10.2 Activation de Liquibase

L'initialisation Liquibase est contrôlée par la propriété :

    eca.liquibase.enabled=true

Lorsque cette propriété est activée, Liquibase exécute les changesets qui n'ont pas encore été appliqués sur la base
définie par `spring.mongodb.uri`.

Lorsque la propriété est désactivée, l'initialisation Liquibase n'est pas exécutée.

La configuration par défaut cible la base `eca` avec Liquibase désactivé afin d'éviter toute modification automatique de
la base principale lors d'un démarrage standard.

Pour effectuer des vérifications manuelles, la connexion doit cibler `eca_test` et l'activation de Liquibase doit être
configurée explicitement si une initialisation est nécessaire.

La configuration effective utilisée pour `eca_automated_test` doit être vérifiée dans les fichiers de configuration et
de tests du projet.

### 10.3 Conséquences pour l'exécution des tests

Avant d'exécuter des tests ou des opérations d'initialisation, il convient de vérifier :

- Que l'URI MongoDB cible bien la base attendue.
- Que les tests automatisés utilisent `eca_automated_test` et non `eca` ou `eca_test`.
- Que les tests ne modifient pas les données utilisées pour les vérifications manuelles.
- Que les collections nécessaires aux tests sont disponibles.
- Que les données utilisées par les tests sont isolées des données de développement.
- Que Liquibase est activé uniquement lorsque l'initialisation de la base concernée est nécessaire.

L'utilisation de bases distinctes permet de tester les migrations et les opérations de persistance sans intervenir sur
les données de la base principale.

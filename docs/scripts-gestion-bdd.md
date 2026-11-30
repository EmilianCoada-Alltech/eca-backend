## 1. Objectif et périmètre

Ce document décrit les scripts PowerShell mis à disposition pour faciliter la gestion de la base de données MongoDB du
projet ECA Backend.

Ces scripts permettent d'effectuer les opérations courantes suivantes :

- **Initialisation (`db-init`)** : création de la structure de la base de données, notamment les collections et les
  index définis dans les changelogs Liquibase.
- **Insertion des données de référence (`db-seed`)** : insertion des données initiales nécessaires au fonctionnement de
  l'application.
- **Réinitialisation (`db-reset`)** : suppression et recréation de la base de développement `eca_test`, suivies de son
  initialisation et de l'insertion des données de référence.
- **Vérification de l'état (`db-status`)** : contrôle de la connexion à MongoDB et de l'état d'initialisation de la base
  de données.

L'objectif est de simplifier les opérations de maintenance et de développement, tout en limitant les manipulations
manuelles et les risques d'intervention sur une mauvaise base de données.

### Bases de données concernées

Les scripts distinguent les bases de données suivantes :

| Base de données      | Utilisation                                                         |
|----------------------|---------------------------------------------------------------------|
| `eca`                | Base de données principale de l'application                         |
| `eca_test`           | Base de données utilisée pour le développement et les tests manuels |
| `eca_automated_test` | Base de données réservée aux tests automatisés                      |

La base `eca_test` est la cible par défaut des opérations de développement. La base `eca_automated_test` est isolée afin
que les tests automatisés ne modifient pas les données utilisées pendant le développement.

La base principale `eca` doit être protégée contre toute opération destructive.

## 2. Prérequis

Avant d'utiliser les scripts de gestion de la base de données, les éléments suivants doivent être installés et
configurés sur le poste de développement.

### Environnement logiciel

- **Java 21** : version du JDK nécessaire à l'exécution de l'application Spring Boot.
- **MongoDB Community Server** : serveur de base de données MongoDB installé et démarré localement.
- **MongoDB Compass** : outil graphique permettant de consulter et de vérifier le contenu des bases de données.
- **PowerShell** : environnement utilisé pour exécuter les scripts de gestion.
- **Maven Wrapper** : fichiers `mvnw` et `mvnw.cmd` présents à la racine du projet. Ils permettent d'exécuter les
  commandes Maven sans nécessiter une installation globale de Maven.

### Vérifications préalables

Avant de lancer une opération, vérifier que :

1. Le serveur MongoDB est démarré et accessible.
2. La connexion MongoDB est configurée avec l'adresse attendue, par défaut `localhost:27017`.
3. Le JDK 21 est disponible dans l'environnement.
4. Les fichiers du projet, notamment le Maven Wrapper et les scripts PowerShell, sont présents.
5. Le terminal PowerShell est ouvert à la racine du projet `eca-backend`.

Les scripts s'appuient sur le Maven Wrapper pour lancer l'application Spring Boot et exécuter les opérations Liquibase.

## 3. Configuration et base de données cible

Les scripts utilisent la configuration MongoDB du projet pour déterminer la base de données sur laquelle les opérations
doivent être exécutées.

### Configuration de connexion

La connexion au serveur MongoDB est définie à l'aide de la propriété :

`spring.mongodb.uri`

Pour l'environnement de développement, la configuration habituelle est :

`mongodb://localhost:27017/eca_test`

Le nom de la base de données est indiqué directement dans l'URI. Il détermine la cible de l'opération Liquibase.

### Configuration de Liquibase

L'initialisation de la base de données repose sur Liquibase, activé à l'aide de la propriété :

`eca.liquibase.enabled`

Lorsque cette propriété vaut `true`, le composant `LiquibaseConfiguration` exécute le changelog indiqué dans la
configuration.

Les scripts peuvent sélectionner un changelog spécifique selon l'opération :

- `db.changelog-structure.xml` pour la création des collections et des index.
- `db.changelog-seed.xml` pour l'insertion des données initiales.
- `db.changelog-master.xml` pour l'exécution de l'ensemble des opérations, dans l'ordre défini par le changelog
  principal.

### Règles de sécurité

Les opérations de réinitialisation doivent être limitées à la base `eca_test`.

La base `eca_automated_test` reste réservée aux tests automatisés et ne doit pas être utilisée pour les opérations de
développement courantes.

La base `eca` est la base principale de l'application. Elle ne doit jamais être ciblée par le script de
réinitialisation.

Avant toute opération, il est donc important de vérifier la base sélectionnée et l'URI MongoDB effectivement utilisée.

## 4. Présentation des scripts

Les scripts de gestion de la base de données sont regroupés dans le répertoire `scripts/` du projet. Ils sont exécutés
depuis PowerShell et s'appuient sur le Maven Wrapper pour lancer les opérations nécessaires.

Chaque script correspond à une opération précise.

### `db-init.ps1` — Initialisation de la base

Ce script exécute le changelog Liquibase dédié à la structure de la base de données.

Il permet de créer les collections et les index définis dans les fichiers de configuration Liquibase, sans insérer les
données de référence.

### `db-seed.ps1` — Insertion des données initiales

Ce script exécute le changelog Liquibase dédié aux données initiales.

Il permet d'insérer les données de référence nécessaires au projet ECA, à partir des fichiers de seed présents dans le
répertoire `db/changelog/data/`.

### `db-reset.ps1` — Réinitialisation de la base de développement

Ce script réinitialise la base de développement `eca_test`.

Il enchaîne les opérations suivantes :

1. Suppression de la base de données cible.
2. Initialisation de sa structure.
3. Insertion des données initiales.

**Attention : cette opération est destructive.** Les données présentes dans `eca_test` sont supprimées avant sa
recréation. Ce script ne doit pas être utilisé sur la base principale `eca`.

### `db-status.ps1` — Vérification de l'état de la base

Ce script permet de contrôler l'état de la base de données et sa disponibilité.

Il sert notamment à vérifier que le serveur MongoDB est accessible et à obtenir des informations sur l'état de la base
ciblée.

## 5. Utilisation des commandes

### 5.1. Initialiser la structure de la base

Pour créer les collections et les index définis dans les changelogs Liquibase, exécuter la commande suivante :

`.\scripts\db-init.ps1`

Cette commande initialise la structure de la base ciblée par la configuration du script.

### 5.2. Insérer les données initiales

Pour insérer les données de référence dans la base de données, exécuter la commande suivante :

`.\scripts\db-seed.ps1`

Cette commande exécute le changelog Liquibase dédié aux données initiales (`db.changelog-seed.xml`). Elle permet
d'insérer les données de référence définies dans les fichiers du répertoire `db/changelog/data/`.

### 5.3. Réinitialiser la base de développement

Pour supprimer puis recréer la base de développement `eca_test`, exécuter :

`.\scripts\db-reset.ps1`

Cette opération enchaîne les étapes suivantes :

1. Suppression de la base de données cible.
2. Initialisation de sa structure.
3. Insertion des données de référence.

**Attention : cette opération est destructive. Toutes les données présentes dans `eca_test` seront supprimées.**

### 5.4. Vérifier l'état de la base

Pour contrôler la disponibilité et l'état de la base de données, exécuter :

`.\scripts\db-status.ps1`

Cette commande permet de vérifier la connexion au serveur MongoDB et d'obtenir des informations sur l'état de la base
ciblée.

### 5.5. Exécution des scripts PowerShell

Si PowerShell bloque l'exécution des scripts en raison de la stratégie d'exécution, il est possible d'autoriser
temporairement les scripts pour la session en cours avec la commande suivante :

`Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass`

Cette modification s'applique uniquement au processus PowerShell courant. Elle ne modifie pas la stratégie d'exécution
permanente du système.

## 6. Sécurité et précautions

### 6.1. Vérification de la base cible

Avant toute exécution, vérifier que le script utilise la bonne base de données MongoDB.

Les bases disponibles ont des rôles distincts :

- `eca` : base principale de l'application.
- `eca_test` : base de développement et de tests manuels.
- `eca_automated_test` : base réservée aux tests automatisés.

Les opérations courantes de développement doivent cibler `eca_test`.

Ne pas supposer qu'une opération utilise la bonne base sans avoir vérifié sa configuration.

### 6.2. Opérations destructives

Le script `db-reset.ps1` supprime la base de données cible avant de la recréer et de réinsérer les données initiales.

Cette opération entraîne la perte définitive des données présentes dans la base supprimée.

Avant de lancer une réinitialisation :

1. Vérifier que la base ciblée est bien `eca_test`.
2. Vérifier qu'aucune donnée à conserver ne se trouve dans cette base.
3. Effectuer une sauvegarde préalable si nécessaire.

La base principale `eca` ne doit jamais être utilisée comme cible du script de réinitialisation.

### 6.3. Protection des environnements

Les environnements de développement et de tests automatisés doivent rester isolés.

- Utiliser `eca_test` pour les opérations manuelles de développement.
- Réserver `eca_automated_test` à l'exécution des tests automatisés.
- Préserver `eca` et ses données, qui correspondent à la base principale de l'application.

Toute opération exceptionnelle visant la base principale doit faire l'objet d'une vérification spécifique et d'une
autorisation préalable.

### 6.4. Bonnes pratiques

Pour limiter les risques d'erreur lors de l'utilisation des scripts :

- Vérifier la configuration MongoDB avant chaque opération.
- Ne pas modifier manuellement les collections techniques utilisées par Liquibase, notamment `DATABASECHANGELOG` et
  `DATABASECHANGELOGLOCK`.
- Éviter de lancer plusieurs opérations d'initialisation ou de réinitialisation simultanément.
- Consulter les journaux d'exécution en cas d'erreur.
- Vérifier le résultat de l'opération dans MongoDB Compass lorsque cela est nécessaire.

Ces précautions permettent de préserver la cohérence de la base de données et le suivi des migrations Liquibase.

## 7. Dépannage

### 7.1. Impossible de se connecter à MongoDB

Si un script ne parvient pas à établir une connexion avec MongoDB, vérifier les éléments suivants :

- Le serveur MongoDB est démarré.
- L'adresse de connexion est correcte (`localhost:27017` par défaut).
- Le port MongoDB est accessible.
- L'URI MongoDB contient le nom de la base de données attendu.

MongoDB Compass peut être utilisé pour vérifier manuellement la connexion au serveur.

### 7.2. Échec de l'exécution d'un script PowerShell

Si PowerShell refuse d'exécuter un script en raison de la stratégie d'exécution, consulter la section 5.5 pour autoriser
temporairement son exécution dans la session courante.

Vérifier également que le terminal est ouvert à la racine du projet et que le fichier PowerShell demandé existe dans le
répertoire `scripts/`.

### 7.3. Échec de l'exécution Maven

Si le script échoue lors du lancement de l'application Spring Boot, vérifier les éléments suivants :

- Java 21 est installé et accessible depuis le terminal.
- Le Maven Wrapper (`mvnw.cmd`) est présent à la racine du projet.
- Les dépendances Maven peuvent être téléchargées.
- Le projet compile correctement.

Consulter les messages affichés dans le terminal pour identifier l'étape à l'origine de l'échec.

### 7.4. Échec d'une opération Liquibase

En cas d'erreur pendant l'exécution d'un changelog Liquibase :

1. Consulter les journaux d'exécution pour identifier le changeset concerné.
2. Vérifier que le fichier XML correspondant existe et que sa syntaxe est correcte.
3. Vérifier que la base MongoDB ciblée est bien celle attendue.
4. Examiner l'état des collections `DATABASECHANGELOG` et `DATABASECHANGELOGLOCK`.

Ne pas supprimer ou modifier manuellement les entrées de suivi Liquibase pour tenter de contourner une erreur sans avoir
identifié sa cause.

### 7.5. Vérification après une erreur

Après un échec, ne pas supposer que l'opération a été entièrement annulée.

Avant de relancer un script :

- Vérifier l'état de la base avec `db-status.ps1`.
- Consulter les journaux de la dernière exécution.
- Vérifier les éventuelles modifications déjà appliquées dans MongoDB.
- Identifier la cause de l'échec avant toute nouvelle tentative.

En cas de doute sur la cohérence de la base, éviter toute opération destructive et procéder à une vérification
préalable.

## 8. Évolutions possibles

### 8.1. Automatisation du démarrage de l'environnement

Une évolution possible consiste à intégrer les scripts de gestion de la base de données dans un environnement Docker.

Cette approche permettrait de faciliter le démarrage de l'environnement de développement et de réduire les différences
de configuration entre les postes de travail.

### 8.2. Enrichissement des scripts

Les scripts pourront être améliorés progressivement afin de renforcer leur robustesse et leur facilité d'utilisation.

Les évolutions envisageables comprennent notamment :

- Une meilleure gestion des erreurs et des messages de retour.
- Des contrôles supplémentaires avant les opérations destructives.
- Une possibilité de sélectionner explicitement la base cible pour les opérations autorisées.
- Une amélioration des informations affichées par le script de vérification de l'état de la base.

### 8.3. Maintenance des données initiales

Les fichiers de données initiales pourront évoluer en fonction des besoins fonctionnels et techniques du projet ECA.

Toute modification des données de référence devra être répercutée dans les changelogs Liquibase correspondants afin de
conserver un historique cohérent des évolutions de la base de données.




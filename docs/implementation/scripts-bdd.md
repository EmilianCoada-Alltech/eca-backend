## 1. Objectif et périmètre

Ce document présente les scripts PowerShell mis à disposition pour faciliter la gestion de la base de données MongoDB du
projet ECA Backend.

Ces scripts automatisent les principales opérations de gestion de la base de développement :

- **Initialisation (`db-init`)** : création de la structure de la base de données à partir des changelogs Liquibase,
  notamment les collections et les index.
- **Insertion des données initiales (`db-seed`)** : exécution des changelogs Liquibase contenant les données de
  référence et les données initiales du projet.
- **Réinitialisation (`db-reset`)** : suppression complète de la base de développement `eca_test`, suivie de la
  recréation de sa structure et de l'insertion des données initiales.
- **Vérification de l'état (`db-status`)** : contrôle de la connexion à MongoDB et affichage d'informations sur la base
  `eca_test`, notamment ses collections et le nombre de changesets Liquibase enregistrés.

L'objectif est de simplifier les opérations courantes de développement, de limiter les manipulations manuelles et de
réduire les risques d'intervention sur une mauvaise base de données.

### Bases de données concernées

Le projet distingue trois bases de données :

| Base de données      | Utilisation                                                                                                                                 |
|----------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| `eca`                | Base principale de l'application. Elle doit être préservée.                                                                                 |
| `eca_test`           | Base utilisée pour le développement et les tests manuels. C'est la seule base ciblée par les scripts de gestion présentés dans ce document. |
| `eca_automated_test` | Base isolée, réservée à l'exécution des tests automatisés.                                                                                  |

Les scripts de gestion sont volontairement limités à `eca_test`. Cette restriction est appliquée directement dans les
scripts PowerShell et dans leur mécanisme commun d'exécution Liquibase.

La base `eca` ne doit pas être ciblée par ces scripts. De même, les opérations manuelles de développement ne doivent pas
être effectuées sur `eca_automated_test`, afin de préserver l'isolation des tests automatisés.

## 2. Prérequis

Avant d'utiliser les scripts de gestion de la base de données, les éléments suivants doivent être installés et
configurés sur le poste de développement.

### Environnement logiciel

- **Java 21 (JDK)** : nécessaire à l'exécution de l'application Spring Boot.
- **MongoDB Community Server** : serveur de base de données MongoDB installé et démarré localement.
- **mongosh** : shell MongoDB requis par les scripts `db-reset.ps1` et `db-status.ps1`.
- **PowerShell** : environnement utilisé pour exécuter les scripts de gestion.
- **Maven Wrapper** : fichiers `mvnw` et `mvnw.cmd` présents à la racine du projet. Ils permettent d'exécuter les
  commandes Maven sans nécessiter une installation globale de Maven.
- **MongoDB Compass (facultatif)** : outil graphique permettant de consulter et de vérifier le contenu des bases de
  données.

### Vérifications préalables

Avant de lancer une opération, vérifier que :

1. Le serveur MongoDB est démarré et accessible.
2. La connexion MongoDB est configurée avec l'adresse attendue, par défaut `localhost:27017`.
3. Le JDK 21 est disponible dans l'environnement.
4. Les fichiers du projet, notamment le Maven Wrapper et les scripts PowerShell, sont présents.
5. Le terminal PowerShell est ouvert à la racine du projet `eca-backend`.

Les scripts s'appuient sur le Maven Wrapper pour lancer l'application Spring Boot et exécuter les opérations Liquibase.

## 3. Configuration et base de données cible

Les scripts de gestion définissent explicitement la base de données cible afin de garantir que les opérations sont
exécutées sur l'environnement de développement `eca_test`.

### Configuration de connexion

La connexion au serveur MongoDB est transmise à l'application Spring Boot à l'aide de la propriété :

`spring.mongodb.uri`

Les scripts de gestion utilisent explicitement l'URI suivante :

`mongodb://localhost:27017/eca_test`

Cette configuration permet aux scripts de gestion de fonctionner indépendamment de la configuration par défaut de
l'application et de limiter leurs opérations à la base `eca_test`.

Le nom de la base de données est donc défini directement par le script d'exécution commun `Invoke-EcaLiquibase.ps1`.

Les opérations Liquibase exécutées par ces scripts ciblent ainsi exclusivement la base `eca_test`, indépendamment de la
configuration MongoDB habituelle de l'application.

### Configuration de Liquibase

L'exécution de Liquibase est contrôlée par la propriété :

`eca.liquibase.enabled`

Les scripts activent explicitement cette propriété avec la valeur `true` lors du lancement de l'application Spring Boot.

Le composant `LiquibaseConfiguration` utilise également la propriété :

`eca.liquibase.changelog`

Elle permet de sélectionner le changelog à exécuter. Si aucune valeur n'est fournie, le changelog principal
`db/changelog/db.changelog-master.xml` est utilisé par défaut.

Les scripts de gestion sélectionnent directement l'un des deux changelogs suivants :

- `db.changelog-structure.xml` : exécution des opérations de création des collections et des index.
- `db.changelog-seed.xml` : insertion des données initiales.

Le changelog principal `db.changelog-master.xml` regroupe ces deux étapes dans l'ordre suivant : structure de la base,
puis insertion des données initiales.

### Règles de sécurité

Les opérations de réinitialisation doivent être limitées à la base `eca_test`.

La base `eca_automated_test` reste réservée aux tests automatisés et ne doit pas être utilisée pour les opérations de
développement courantes.

La base `eca` est la base principale de l'application. Elle ne doit jamais être ciblée par le script de
réinitialisation.

Avant toute opération, il est donc important de vérifier la base sélectionnée et l'URI MongoDB effectivement utilisée.

## 4. Présentation des scripts

Les scripts de gestion de la base de données sont regroupés dans le répertoire `../../scripts/db` du projet.

Ils sont exécutés depuis PowerShell et utilisent MongoDB ainsi que le Maven Wrapper selon les opérations effectuées.

### `db-init.ps1` — Initialisation de la base

Ce script lance l'initialisation de la structure de la base de données en appelant `Invoke-EcaLiquibase.ps1` avec le
changelog `structure`.

Il permet de créer les collections et les index définis dans les changelogs Liquibase, sans insérer les données
initiales.

### `db-seed.ps1` — Insertion des données initiales

Ce script appelle `Invoke-EcaLiquibase.ps1` avec le changelog `seed`.

Il exécute les fichiers Liquibase contenant les données initiales du projet, regroupés dans le répertoire
`../../src/main/resources/db/changelog/data`.

### `db-reset.ps1` — Réinitialisation de la base de développement

Ce script réinitialise intégralement la base de développement `eca_test`.

Il enchaîne les opérations suivantes :

1. Demande une confirmation en exigeant la saisie de `eca_test`.
2. Supprime la base de données avec `mongosh`.
3. Recrée sa structure en appelant `db-init.ps1`.
4. Insère les données initiales en appelant `db-seed.ps1`.

**Attention : cette opération est destructive.** Toutes les collections et toutes les données présentes dans `eca_test`
sont supprimées avant sa recréation.

### `db-status.ps1` — Vérification de l'état de la base

Ce script utilise `mongosh` pour vérifier la connexion à la base `eca_test`.

Il affiche notamment :

- Le nom de la base de données.
- L'état de la connexion.
- Le nombre de collections.
- Le nombre de changesets enregistrés dans `DATABASECHANGELOG`.
- La liste des collections présentes dans la base.

### `Invoke-EcaLiquibase.ps1` — Exécution commune de Liquibase

Ce script constitue le mécanisme commun d'exécution des opérations Liquibase.

Il est appelé par `db-init.ps1` et `db-seed.ps1` avec le type de changelog à exécuter (`structure` ou `seed`).

Il effectue notamment les opérations suivantes :

- Vérification que la base cible est bien `eca_test`.
- Vérification de la présence du Maven Wrapper.
- Construction de l'URI de connexion MongoDB.
- Sélection du changelog Liquibase correspondant à l'opération demandée.
- Lancement de l'application Spring Boot avec Liquibase activé et le changelog sélectionné.
- Vérification du code de retour de l'exécution.

## 5. Utilisation des commandes

Les commandes suivantes doivent être exécutées depuis un terminal PowerShell ouvert à la racine du projet `eca-backend`.

### 5.1. Initialiser la structure de la base

Pour créer les collections et les index définis dans les changelogs Liquibase, exécuter :

```powershell
.\scripts\db\db-init.ps1
```

Cette commande exécute le changelog `db.changelog-structure.xml` sur la base `eca_test`.

### 5.2. Insérer les données initiales

Pour insérer les données initiales dans la base de données, exécuter :

```powershell
.\scripts\db\db-seed.ps1
```

Cette commande exécute le changelog `db.changelog-seed.xml` sur la base `eca_test`.

### 5.3. Réinitialiser la base de développement

Pour supprimer puis recréer intégralement la base de développement `eca_test`, exécuter :

```powershell
.\scripts\db\db-reset.ps1
```

Le script demande de saisir `eca_test` pour confirmer l'opération.

Après confirmation, il enchaîne les étapes suivantes :

1. Suppression de la base `eca_test`.
2. Initialisation de sa structure.
3. Insertion des données initiales.

**Attention : cette opération est destructive. Toutes les collections et toutes les données présentes dans `eca_test`
seront supprimées.**

### 5.4. Vérifier l'état de la base

Pour contrôler la disponibilité et l'état de la base de données, exécuter :

```powershell
.\scripts\db\db-status.ps1
```

Cette commande vérifie la connexion à `eca_test` et affiche les informations disponibles sur ses collections et son
suivi Liquibase.

### 5.5. Exécution des scripts PowerShell

Si PowerShell bloque l'exécution des scripts en raison de la stratégie d'exécution, il est possible d'autoriser
temporairement leur exécution pour la session en cours avec la commande suivante :

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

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

Les scripts présentés dans ce document ne doivent jamais être utilisés pour intervenir sur la base principale `eca`.
Toute opération exceptionnelle sur cette base doit être réalisée séparément, avec une procédure spécifique, après
vérification et autorisation préalables.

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
répertoire `../../scripts/db`.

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
- Une amélioration des informations affichées par le script de vérification de l'état de la base.

### 8.3. Maintenance des données initiales

Les fichiers de données initiales pourront évoluer en fonction des besoins fonctionnels et techniques du projet ECA.

Toute évolution des données de référence devra être intégrée dans un nouveau changeset Liquibase, sans modifier les
changesets déjà exécutés. Cette approche permet de conserver un historique cohérent et reproductible des évolutions de
la base.




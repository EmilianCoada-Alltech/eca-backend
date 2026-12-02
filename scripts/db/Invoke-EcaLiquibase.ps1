param(
# Définit le changelog Liquibase à exécuter.
# Seules les valeurs "structure" et "seed" sont acceptées.
    [Parameter(Mandatory = $true)]
    [ValidateSet("structure", "seed")]
    [string]$Changelog,

# Définit le nom de la base MongoDB cible.
# La valeur par défaut correspond à la base de test.
    [string]$DatabaseName = "eca_test"
)

# Interrompt le script dès qu'une commande génère une erreur.
$ErrorActionPreference = "Stop"

# Vérifie que les opérations sont exclusivement autorisées sur eca_test.
if ($DatabaseName -cne "eca_test")
{
    throw "Safety restriction: database operations are only permitted on eca_test."
}

# Récupère le chemin absolu de la racine du projet à partir de l'emplacement du script.
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "../..")).Path

# Construit le chemin vers le Maven Wrapper du projet.
$mavenWrapper = Join-Path $projectRoot "mvnw.cmd"

# Construit l'URI de connexion MongoDB vers la base cible.
$mongoUri = "mongodb://localhost:27017/$DatabaseName"

# Sélectionne le fichier changelog Liquibase correspondant à l'opération demandée.
$changelogPath = switch ($Changelog)
{
    "structure" {
        "db/changelog/db.changelog-structure.xml"
    }
    "seed"      {
        "db/changelog/db.changelog-seed.xml"
    }
}

# Vérifie que le Maven Wrapper existe avant de lancer Liquibase.
if (-not (Test-Path $mavenWrapper))
{
    throw "Maven Wrapper not found: $mavenWrapper"
}

# Affiche la base de données cible et le changelog qui sera exécuté.
Write-Host "Database: $DatabaseName"
Write-Host "Changelog: $changelogPath"

# Positionne le répertoire de travail à la racine du projet.
Push-Location $projectRoot

try
{
    # Lance l'application Spring Boot sans serveur web afin d'exécuter Liquibase.
    # Transmet les paramètres de connexion MongoDB et de configuration du changelog.
    & $mavenWrapper spring-boot:run `
        "-Dspring-boot.run.arguments=--spring.mongodb.uri=$mongoUri --eca.liquibase.enabled=true --eca.liquibase.changelog=$changelogPath --spring.main.web-application-type=none"

    # Vérifie le code de sortie de Maven et signale tout échec de l'exécution Liquibase.
    if ($LASTEXITCODE -ne 0)
    {
        throw "Liquibase execution failed with exit code $LASTEXITCODE"
    }
}
finally
{
    # Restaure le répertoire de travail initial, même si une erreur survient.
    Pop-Location
}
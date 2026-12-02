# Interrompt le script dès qu'une commande génère une erreur.
$ErrorActionPreference = "Stop"

# Exécute le script de gestion Liquibase avec le changelog des données initiales
# afin d'insérer les données de référence dans la base de données.
& "$PSScriptRoot/Invoke-EcaLiquibase.ps1" -Changelog seed

# Vérifie le code de sortie de l'exécution Liquibase.
# Interrompt le processus si l'insertion des données a échoué.
if ($LASTEXITCODE -ne 0)
{
    throw "Database seeding failed."
}
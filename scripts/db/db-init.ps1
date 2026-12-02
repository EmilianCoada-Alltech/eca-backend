# Interrompt le script dès qu'une commande génère une erreur.
$ErrorActionPreference = "Stop"

# Exécute le script de gestion Liquibase avec le changelog de structure
# afin d'initialiser la structure de la base de données.
& "$PSScriptRoot/Invoke-EcaLiquibase.ps1" -Changelog structure

# Vérifie le code de sortie de l'exécution Liquibase.
# Interrompt le processus si l'initialisation a échoué.
if ($LASTEXITCODE -ne 0)
{
    throw "Database initialisation failed."
}
# Interrompt le script dès qu'une commande génère une erreur.
$ErrorActionPreference = "Stop"

# Définit le nom de la base de données autorisée pour la réinitialisation.
$databaseName = "eca_test"

# Vérifie que la réinitialisation cible exclusivement la base de test eca_test.
if ($databaseName -cne "eca_test")
{
    throw "Safety restriction: reset is only permitted on eca_test."
}

# Construit l'URI de connexion MongoDB vers la base de test.
$mongoUri = "mongodb://localhost:27017/$databaseName"

# Avertit l'utilisateur de la suppression définitive de la base et de son contenu.
Write-Host ""
Write-Host "WARNING: This will permanently delete database '$databaseName'." -ForegroundColor Yellow
Write-Host "All collections and data inside it will be lost." -ForegroundColor Yellow

# Demande une confirmation explicite avant de poursuivre la réinitialisation.
$confirmation = Read-Host "Type eca_test to confirm"

# Annule l'opération si la confirmation saisie ne correspond pas au nom de la base.
if ($confirmation -cne $databaseName)
{
    Write-Host "Reset cancelled." -ForegroundColor Yellow
    exit 0
}

# Vérifie que le client MongoDB Shell (mongosh) est disponible sur le système.
if (-not (Get-Command mongosh -ErrorAction SilentlyContinue))
{
    throw "mongosh was not found."
}

# Supprime la base de données de test existante.
Write-Host "Dropping database '$databaseName'..."

& mongosh $mongoUri --quiet --eval "db.dropDatabase()"

# Vérifie que la suppression de la base de données s'est terminée correctement.
if ($LASTEXITCODE -ne 0)
{
    throw "Could not drop database '$databaseName'."
}

Write-Host "Database dropped successfully."

# Recrée la structure de la base de données à partir du changelog Liquibase.
Write-Host "Recreating database structure..."
& "$PSScriptRoot/db-init.ps1"

# Insère les données de référence et les données de test.
Write-Host "Inserting seed data..."
& "$PSScriptRoot/db-seed.ps1"

# Confirme la fin de la réinitialisation de la base de données de test.
Write-Host ""
Write-Host "Database reset completed successfully." -ForegroundColor Green
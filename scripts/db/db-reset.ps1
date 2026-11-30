$ErrorActionPreference = "Stop"

# Safety: reset is restricted to eca_test
$databaseName = "eca_test"

if ($databaseName -cne "eca_test")
{
    throw "Safety restriction: reset is only permitted on eca_test."
}

$mongoUri = "mongodb://localhost:27017/$databaseName"

Write-Host ""
Write-Host "WARNING: This will permanently delete database '$databaseName'." -ForegroundColor Yellow
Write-Host "All collections and data inside it will be lost." -ForegroundColor Yellow

$confirmation = Read-Host "Type eca_test to confirm"

if ($confirmation -cne $databaseName)
{
    Write-Host "Reset cancelled." -ForegroundColor Yellow
    exit 0
}

if (-not (Get-Command mongosh -ErrorAction SilentlyContinue))
{
    throw "mongosh was not found."
}

Write-Host "Dropping database '$databaseName'..."

& mongosh $mongoUri --quiet --eval "db.dropDatabase()"

if ($LASTEXITCODE -ne 0)
{
    throw "Could not drop database '$databaseName'."
}

Write-Host "Database dropped successfully."

Write-Host "Recreating database structure..."
& "$PSScriptRoot/db-init.ps1"

Write-Host "Inserting seed data..."
& "$PSScriptRoot/db-seed.ps1"

Write-Host ""
Write-Host "Database reset completed successfully." -ForegroundColor Green

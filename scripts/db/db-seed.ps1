$ErrorActionPreference = "Stop"

& "$PSScriptRoot/Invoke-EcaLiquibase.ps1" -Changelog seed

if ($LASTEXITCODE -ne 0)
{
    throw "Database seeding failed."
}
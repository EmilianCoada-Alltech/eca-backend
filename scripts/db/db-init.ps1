$ErrorActionPreference = "Stop"

& "$PSScriptRoot/Invoke-EcaLiquibase.ps1" -Changelog structure

if ($LASTEXITCODE -ne 0)
{
    throw "Database initialisation failed."
}
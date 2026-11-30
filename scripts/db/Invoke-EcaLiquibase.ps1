param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("structure", "seed")]
    [string]$Changelog,

    [string]$DatabaseName = "eca_test"
)

$ErrorActionPreference = "Stop"

# Safety: only eca_test is allowed
if ($DatabaseName -cne "eca_test")
{
    throw "Safety restriction: database operations are only permitted on eca_test."
}

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "../..")).Path
$mavenWrapper = Join-Path $projectRoot "mvnw.cmd"

$mongoUri = "mongodb://localhost:27017/$DatabaseName"

$changelogPath = switch ($Changelog)
{
    "structure" {
        "db/changelog/db.changelog-structure.xml"
    }
    "seed"      {
        "db/changelog/db.changelog-seed.xml"
    }
}

if (-not (Test-Path $mavenWrapper))
{
    throw "Maven Wrapper not found: $mavenWrapper"
}

Write-Host "Database: $DatabaseName"
Write-Host "Changelog: $changelogPath"

Push-Location $projectRoot

try
{
    & $mavenWrapper spring-boot:run `
        "-Dspring-boot.run.arguments=--spring.mongodb.uri=$mongoUri --eca.liquibase.enabled=true --eca.liquibase.changelog=$changelogPath --spring.main.web-application-type=none"

    if ($LASTEXITCODE -ne 0)
    {
        throw "Liquibase execution failed with exit code $LASTEXITCODE"
    }
}
finally
{
    Pop-Location
}

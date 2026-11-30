$ErrorActionPreference = "Stop"

$databaseName = "eca_test"
$mongoUri = "mongodb://localhost:27017/$databaseName"

if (-not (Get-Command mongosh -ErrorAction SilentlyContinue))
{
    throw "mongosh was not found."
}

Write-Host "Checking MongoDB database: $databaseName"

& mongosh $mongoUri --quiet --eval "const collections = db.getCollectionNames(); printjson({ database: db.getName(), connected: true, collectionCount: collections.length, changesetCount: db.DATABASECHANGELOG.countDocuments(), collections: collections.sort() });"

if ($LASTEXITCODE -ne 0)
{
    throw "MongoDB status check failed."
}

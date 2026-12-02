# Interrompt le script dès qu'une commande génère une erreur.
$ErrorActionPreference = "Stop"

# Définit la base de données de test à vérifier.
$databaseName = "eca_test"

# Construit l'URI de connexion MongoDB vers la base de test.
$mongoUri = "mongodb://localhost:27017/$databaseName"

# Vérifie que le client MongoDB Shell (mongosh) est disponible sur le système.
if (-not (Get-Command mongosh -ErrorAction SilentlyContinue))
{
    throw "mongosh was not found."
}

# Affiche le nom de la base de données dont l'état va être contrôlé.
Write-Host "Checking MongoDB database: $databaseName"

# Interroge MongoDB pour récupérer le nom de la base, le nombre de collections,
# le nombre de changelogs Liquibase exécutés et la liste des collections.
# Affiche les informations obtenues au format JSON.
& mongosh $mongoUri --quiet --eval "const collections = db.getCollectionNames(); printjson({ database: db.getName(), connected: true, collectionCount: collections.length, changesetCount: db.DATABASECHANGELOG.countDocuments(), collections: collections.sort() });"

# Vérifie que la commande MongoDB s'est exécutée correctement.
if ($LASTEXITCODE -ne 0)
{
    throw "MongoDB status check failed."
}
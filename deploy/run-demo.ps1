param([int]$Port=8080)
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$jar=Join-Path $root 'green-travel-1.0.0.jar'
if(-not (Test-Path -LiteralPath $jar)){$jar=Join-Path $root 'backend\target\green-travel-1.0.0.jar'}
if(-not (Test-Path -LiteralPath $jar)){throw 'Build first: deploy\build-final.ps1, or extract the runnable release.'}
if(-not (Get-Command java -ErrorAction SilentlyContinue)){throw 'Java 21+ is required. Install JDK 21 and reopen PowerShell.'}
$data=Join-Path $root '.data';New-Item -ItemType Directory -Path $data -Force|Out-Null
$db=(Join-Path $data 'final-demo').Replace('\','/')
$env:DB_URL="jdbc:h2:file:$db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_ON_EXIT=FALSE"
$env:DB_USER='sa';$env:DB_PASSWORD='';$env:SEED_DEMO='true'
$env:SERVER_ADDRESS='127.0.0.1';$env:SERVER_PORT="$Port"
Write-Output "Open http://127.0.0.1:$Port after Started appears. Ctrl+C stops the server. Data stays in .data."
& java -jar $jar
exit $LASTEXITCODE

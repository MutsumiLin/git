param([string]$MavenRepository='', [switch]$Offline)
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$old=Get-Location
try {
 Set-Location (Join-Path $root 'frontend')
 $npmArgs=@('ci');if($Offline){$npmArgs+='--offline'}
 & npm.cmd @npmArgs
 if($LASTEXITCODE -ne 0){throw 'npm ci failed'}
 & npm.cmd test
 if($LASTEXITCODE -ne 0){throw 'Frontend tests failed'}
 & npm.cmd run build
 if($LASTEXITCODE -ne 0){throw 'Frontend build failed'}
 Set-Location (Join-Path $root 'backend')
 $argsList=@('-B','-ntp');if($Offline){$argsList+='-o'}
 if($MavenRepository){$argsList+="-Dmaven.repo.local=$MavenRepository"}
 & .\mvnw.cmd @argsList clean verify
 if($LASTEXITCODE -ne 0){throw 'Backend tests failed'}
 $static=[IO.Path]::GetFullPath((Join-Path $root 'backend\target\classes\static'))
 if(-not $static.StartsWith((Join-Path $root 'backend\target\'),[StringComparison]::OrdinalIgnoreCase)){throw 'Unsafe generated output path'}
 if(Test-Path -LiteralPath $static){Remove-Item -LiteralPath $static -Recurse -Force}
 New-Item -ItemType Directory -Path $static -Force|Out-Null
 Copy-Item -Path (Join-Path $root 'frontend\dist\*') -Destination $static -Recurse
 & .\mvnw.cmd @argsList '-DskipTests' package
 if($LASTEXITCODE -ne 0){throw 'Final jar packaging failed'}
 Write-Output 'Ready: backend\target\green-travel-1.0.0.jar; frontend is included.'
}finally {Set-Location $old}

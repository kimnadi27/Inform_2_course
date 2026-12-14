$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
New-Item -ItemType Directory -Force out | Out-Null
$sources = @(Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -d out @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp out pr15.SelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp out pr15.Main

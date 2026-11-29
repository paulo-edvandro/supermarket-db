$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$mavenCommand = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if ($mavenCommand) { $mavenPath = $mavenCommand.Source } else {
    $wrapperRoot = Join-Path $env:USERPROFILE '.m2\wrapper\dists'
    $mavenPath = Get-ChildItem -LiteralPath $wrapperRoot -Filter mvn.cmd -File -Recurse -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $mavenPath) { throw 'Maven ausente: use Maven 3.9.x portatil e seu bin no PATH da sessao.' }
Push-Location $projectRoot
try {
    & $mavenPath -B -f populador/pom.xml "-Dmaven.repo.local=$projectRoot/.m2-local" clean verify
    if ($LASTEXITCODE -ne 0) { throw "Maven falhou: $LASTEXITCODE" }
} finally { Pop-Location }

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$output = Join-Path $projectRoot '.build-check'
New-Item -ItemType Directory -Force -Path $output | Out-Null
$sources = Get-ChildItem -LiteralPath (Join-Path $projectRoot 'src') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName
javac --release 17 -encoding UTF-8 -d $output $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp $output org.example.service.ServiceRegressionTest
exit $LASTEXITCODE

$ErrorActionPreference = 'Stop'
$projectDir = $PSScriptRoot
Set-Location $projectDir

$jdkCandidates = @(
    $env:JAVA_HOME,
    'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot',
    'C:\Program Files\Java\jdk-21',
    'C:\Program Files\Microsoft\jdk-21'
) | Where-Object { $_ } | Select-Object -Unique
$javaHome21 = $null
foreach ($candidate in $jdkCandidates) {
    $candidateJava = Join-Path $candidate 'bin\java.exe'
    if (Test-Path $candidateJava) {
        $candidateVersion = (& $candidateJava -version 2>&1 | Out-String -ErrorAction SilentlyContinue)
        if ($candidateVersion -match 'version "21\.') { $javaHome21 = $candidate; break }
    }
}

if (-not $javaHome21) {
    $javaOnPath = Get-Command java -ErrorAction SilentlyContinue
    if ($javaOnPath) {
        $candidateVersion = (& $javaOnPath.Source -version 2>&1 | Out-String -ErrorAction SilentlyContinue)
        if ($candidateVersion -match 'version "21\.') { $javaHome21 = Split-Path (Split-Path $javaOnPath.Source -Parent) -Parent }
    }
}

if (-not $javaHome21) {
    Write-Host 'Back2Owner requires a Java 21 JDK. Install one, then rerun this launcher.' -ForegroundColor Red
    exit 1
}

if ($env:JAVA_HOME -ne $javaHome21) { $env:JAVA_HOME = $javaHome21 }
$env:Path = (Join-Path $javaHome21 'bin') + ';' + $env:Path
Write-Host "Using Java 21 at $javaHome21" -ForegroundColor DarkGray
Write-Host 'Starting Back2Owner desktop app. First launch downloads Maven and dependencies.' -ForegroundColor Cyan
& "$projectDir\mvnw.cmd" -q javafx:run
exit $LASTEXITCODE

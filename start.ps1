$ErrorActionPreference = 'Stop'
$projectDir = $PSScriptRoot
Set-Location $projectDir

$jdkCandidates = @(
    'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot',
    'C:\Program Files\Java\jdk-21',
    'C:\Program Files\Microsoft\jdk-21',
    $env:JAVA_HOME
) | Where-Object { $_ } | Select-Object -Unique
$javaHome21 = $null
foreach ($candidate in $jdkCandidates) {
    $releaseFile = Join-Path $candidate 'release'
    $candidateJava = Join-Path $candidate 'bin\java.exe'
    if ((Test-Path $candidateJava) -and (Test-Path $releaseFile)) {
        $releaseInfo = Get-Content -LiteralPath $releaseFile -Raw
        if ($releaseInfo -match '(?m)^JAVA_VERSION="21(?:\.|"|-)') { $javaHome21 = $candidate; break }
    }
}

if (-not $javaHome21) {
    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCommand) {
        Write-Host "Java found on PATH at $($javaCommand.Source), but its JDK folder was not identified as Java 21." -ForegroundColor DarkYellow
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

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
    if ((Test-Path (Join-Path $candidate 'bin\jpackage.exe')) -and (Test-Path $releaseFile)) {
        if ((Get-Content -LiteralPath $releaseFile -Raw) -match '(?m)^JAVA_VERSION="21(?:\.|"|-)') {
            $javaHome21 = $candidate
            break
        }
    }
}
if (-not $javaHome21) { throw 'Packaging requires a Java 21 JDK that includes jpackage.exe.' }
$env:JAVA_HOME = $javaHome21
$env:Path = (Join-Path $javaHome21 'bin') + ';' + $env:Path

$moduleDir = Join-Path $projectDir 'target\javafx-modules'
$inputDir = Join-Path $projectDir 'target\package-input'
$outputDir = Join-Path $projectDir 'target\windows-app'
New-Item -ItemType Directory -Force -Path $moduleDir | Out-Null
& (Join-Path $projectDir 'mvnw.cmd') '-q' 'clean' 'package' 'dependency:copy-dependencies' '-DincludeGroupIds=org.openjfx' '-DincludeClassifiers=win' "-DoutputDirectory=$moduleDir"
if ($LASTEXITCODE -ne 0) { throw 'Maven build or JavaFX module download failed.' }

$appJar = Join-Path $projectDir 'target\back2owner-1.0.0.jar'
if (-not (Test-Path $appJar)) { throw 'The packaged application JAR was not created.' }
New-Item -ItemType Directory -Force -Path $inputDir | Out-Null
Copy-Item -LiteralPath $appJar -Destination $inputDir

$jpackage = Join-Path $javaHome21 'bin\jpackage.exe'
$modulePath = (Join-Path $javaHome21 'jmods') + ';' + $moduleDir
& $jpackage '--type' 'app-image' '--dest' $outputDir '--name' 'Back2Owner' '--input' $inputDir '--main-jar' 'back2owner-1.0.0.jar' '--main-class' 'com.back2owner.app.Back2OwnerApp' '--module-path' $modulePath '--add-modules' 'javafx.controls,javafx.web,java.sql,java.naming,java.logging' '--java-options' '--add-modules=javafx.controls,javafx.web,java.sql,java.naming,java.logging' '--app-version' '1.0.0' '--description' 'Campus lost and found desktop application'
if ($LASTEXITCODE -ne 0) { throw 'jpackage could not create the Windows application image.' }

$exe = Join-Path $outputDir 'Back2Owner\Back2Owner.exe'
if (-not (Test-Path $exe)) { throw "Packaging finished but the executable was not found: $exe" }
Write-Host "Windows app is ready: $exe" -ForegroundColor Green

@echo off
setlocal
set "MVN_VERSION=3.9.9"
set "MVN_BASE=%USERPROFILE%\.m2\wrapper\dists"
set "MVN_HOME=%MVN_BASE%\apache-maven-%MVN_VERSION%"
if not exist "%MVN_HOME%\bin\mvn.cmd" (
  echo Downloading Apache Maven %MVN_VERSION% for this project...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Add-Type -AssemblyName System.IO.Compression.FileSystem; $base=Join-Path $env:USERPROFILE '.m2\wrapper\dists'; New-Item -ItemType Directory -Force -Path $base | Out-Null; $zip=Join-Path $base 'apache-maven-%MVN_VERSION%-bin.zip'; if (!(Test-Path $zip) -or (Get-Item $zip).Length -lt 5000000) { Remove-Item $zip -Force -ErrorAction SilentlyContinue; Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip' -OutFile $zip }; [System.IO.Compression.ZipFile]::ExtractToDirectory($zip,$base)"
  if errorlevel 1 exit /b 1
)
call "%MVN_HOME%\bin\mvn.cmd" %*
endlocal

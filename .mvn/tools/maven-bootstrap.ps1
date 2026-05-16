param(
    [Parameter(ValueFromRemainingArguments=$true)]
    [string[]]$MavenArgs
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$mavenVersion = "3.9.9"
$mavenDir = Join-Path $projectRoot ".mvn\apache-maven-$mavenVersion"
$mavenCmd = Join-Path $mavenDir "bin\mvn.cmd"

function Test-Jdk($javaHome) {
    if ([string]::IsNullOrWhiteSpace($javaHome)) { return $false }
    return (Test-Path (Join-Path $javaHome "bin\java.exe")) -and (Test-Path (Join-Path $javaHome "bin\javac.exe"))
}

function Select-BestJdk {
    $candidates = New-Object System.Collections.Generic.List[string]

    if ($env:JAVA_HOME) { $candidates.Add($env:JAVA_HOME) }

    $roots = @(
        (Join-Path $env:USERPROFILE ".jdks"),
        "C:\Program Files\Java",
        "C:\Program Files\Eclipse Adoptium",
        "C:\Program Files\Microsoft",
        "C:\Program Files\Amazon Corretto"
    )

    foreach ($root in $roots) {
        if (Test-Path $root) {
            Get-ChildItem -Path $root -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates.Add($_.FullName)
                Get-ChildItem -Path $_.FullName -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                    $candidates.Add($_.FullName)
                }
            }
        }
    }

    $valid = $candidates | Where-Object { Test-Jdk $_ } | Select-Object -Unique
    if (-not $valid -or $valid.Count -eq 0) { return $null }

    # Prefer Java 21/17/26 etc. Any JDK >= 17 is OK. Sort by folder name descending to get a recent JDK.
    return ($valid | Sort-Object -Descending | Select-Object -First 1)
}

if (-not (Test-Jdk $env:JAVA_HOME)) {
    $detectedJdk = Select-BestJdk
    if ($detectedJdk) {
        $env:JAVA_HOME = $detectedJdk
        $env:PATH = (Join-Path $detectedJdk "bin") + ";" + $env:PATH
        Write-Host "JDK detecte automatiquement: $detectedJdk" -ForegroundColor Green
    } else {
        Write-Host "ERREUR: Maven a besoin d'un JDK, pas seulement d'un JRE." -ForegroundColor Red
        Write-Host "Installe JDK 17 ou 21, puis relance run-dev-h2.bat." -ForegroundColor Yellow
        Write-Host "Lien conseille: https://adoptium.net/temurin/releases/?version=21" -ForegroundColor Yellow
        Write-Host "Si IntelliJ a deja un JDK, configure JAVA_HOME vers ce dossier JDK." -ForegroundColor Yellow
        exit 1
    }
} else {
    Write-Host "JDK utilise: $env:JAVA_HOME" -ForegroundColor Green
    $env:PATH = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:PATH
}

& (Join-Path $env:JAVA_HOME "bin\java.exe") -version

if (-not (Test-Path $mavenCmd)) {
    Write-Host "Maven n'est pas installe. Telechargement automatique de Maven $mavenVersion..." -ForegroundColor Yellow
    $zipPath = Join-Path $env:TEMP "apache-maven-$mavenVersion-bin.zip"
    $url = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"

    if (-not (Test-Path $zipPath)) {
        Invoke-WebRequest -Uri $url -OutFile $zipPath
    }

    if (Test-Path $mavenDir) {
        Remove-Item $mavenDir -Recurse -Force
    }
    Expand-Archive -Path $zipPath -DestinationPath (Join-Path $projectRoot ".mvn") -Force
}

& $mavenCmd @MavenArgs
exit $LASTEXITCODE

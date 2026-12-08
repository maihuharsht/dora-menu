$ErrorActionPreference = "Stop"
$gradleVersion = "9.6.0"
$distributionName = "gradle-$gradleVersion-bin.zip"
$downloadUrl = "https://services.gradle.org/distributions/$distributionName"
$cacheRoot = Join-Path $env:LOCALAPPDATA "DoraMenu\gradle-bootstrap"
$zipPath = Join-Path $cacheRoot $distributionName
$gradleHome = Join-Path $cacheRoot "gradle-$gradleVersion"
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path

New-Item -ItemType Directory -Force -Path $cacheRoot | Out-Null

if (-not (Test-Path (Join-Path $gradleHome "bin\gradle.bat"))) {
    if (-not (Test-Path $zipPath)) {
        Write-Host "Downloading Gradle $gradleVersion..."
        Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath
    }

    Write-Host "Extracting Gradle..."
    Expand-Archive -Path $zipPath -DestinationPath $cacheRoot -Force
}

$gradleBat = Join-Path $gradleHome "bin\gradle.bat"
Write-Host "Generating the Gradle wrapper in $projectRoot..."
& $gradleBat -p $projectRoot wrapper --gradle-version $gradleVersion --distribution-type bin

if ($LASTEXITCODE -ne 0) {
    throw "Gradle wrapper generation failed with exit code $LASTEXITCODE"
}

Write-Host "Wrapper ready. Build with: .\gradlew.bat :app:assembleDebug"

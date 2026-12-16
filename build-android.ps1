param(
    [ValidateSet("assembleDebug", "assembleRelease", "lintDebug", "testAndroidHostTest")]
    [string]$Task = "assembleDebug"
)

$ErrorActionPreference = "Stop"

$projectDirectory = $PSScriptRoot
$projectParent = Split-Path -Parent $projectDirectory
$projectName = Split-Path -Leaf $projectDirectory
$availableDrive = $null

foreach ($letter in @("K", "L", "M", "N", "P", "Q", "R", "S", "T")) {
    if (-not (Test-Path -LiteralPath "${letter}:\")) {
        $availableDrive = $letter
        break
    }
}

if (-not $availableDrive) {
    throw "No temporary drive letter is available."
}

$androidStudioJbr = "C:\Program Files\Android\Android Studio\jbr"
$androidSdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"

if (-not (Test-Path -LiteralPath $androidStudioJbr)) {
    throw "Android Studio Java was not found at: $androidStudioJbr"
}
if (-not (Test-Path -LiteralPath $androidSdk)) {
    throw "Android SDK was not found at: $androidSdk"
}

$env:JAVA_HOME = $androidStudioJbr
$env:ANDROID_HOME = $androidSdk

Write-Host "Mapping temporary drive ${availableDrive}: for the project..."
subst "${availableDrive}:" $projectParent
if ($LASTEXITCODE -ne 0) {
    throw "Could not map temporary drive ${availableDrive}:."
}

$mappedProject = "${availableDrive}:\$projectName"
try {
    Push-Location -LiteralPath $mappedProject
    try {
        Write-Host "Running Android $Task. The first run may take 5-15 minutes..."
        $gradleProject = if ($Task -eq "testAndroidHostTest") { "shared" } else { "androidApp" }
        & ".\gradlew.bat" ":${gradleProject}:$Task" --no-daemon --console=plain --no-configuration-cache "-Pkotlin.incremental=false" "-Pksp.incremental=false"
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle build failed with exit code $LASTEXITCODE."
        }
    }
    finally {
        Pop-Location
    }
}
finally {
    subst "${availableDrive}:" /d
}

Write-Host "BUILD SUCCESSFUL"
if ($Task -eq "assembleDebug") {
    $apkPath = Join-Path $projectDirectory "androidApp\build\outputs\apk\debug\androidApp-debug.apk"
    if (-not (Test-Path -LiteralPath $apkPath)) {
        throw "Build completed but the APK was not found at: $apkPath"
    }
    Write-Host "APK: $apkPath"
}

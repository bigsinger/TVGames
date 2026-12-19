[CmdletBinding()]
param([string]$Serial='emulator-5554')
$ErrorActionPreference='Stop'
Push-Location -LiteralPath (Split-Path -Parent $PSScriptRoot)
try {
    if ($env:JAVA17_HOME) { $env:JAVA_HOME=$env:JAVA17_HOME }
    if (!$env:ANDROID_HOME -and (Test-Path 'D:\Android\Sdk')) { $env:ANDROID_HOME='D:\Android\Sdk' }
    $version=(ConvertFrom-StringData (Get-Content -Raw hub/version.properties)).VERSION_NAME
    if ($version -notmatch '^\d+\.\d+\.\d+$') { throw 'Invalid hub version' }
    $apk=(Get-Item -LiteralPath "release/TVGames-release-$version.apk").FullName
    python tools/check_tv_apk.py $apk --phone --release --arm64-only
    if ($LASTEXITCODE) { throw 'APK verification failed' }
    adb -s $Serial install -r $apk
    if ($LASTEXITCODE) { throw 'Hub installation failed' }
    $installed=adb -s $Serial shell dumpsys package com.bigsinger.tvgames
    if ($LASTEXITCODE -or !($installed | Where-Object { $_.Trim() -eq "versionName=$version" })) {
        throw 'Installed hub version mismatch'
    }
    Write-Output "TVGames $version installed on $Serial"
} finally {
    Pop-Location
}

[CmdletBinding()]
param([string]$Game = 'all', [switch]$DryRun)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $root
try {
    $env:TEMP = 'E:\temp\TVGames'
    $env:TMP = $env:TEMP
    New-Item -ItemType Directory -Path $env:TEMP -Force | Out-Null
    if ($env:JAVA17_HOME) {
        $env:JAVA_HOME = $env:JAVA17_HOME
    } elseif (Test-Path -LiteralPath 'D:\Java\jdk-17.0.13+11\bin\javac.exe') {
        $env:JAVA_HOME = 'D:\Java\jdk-17.0.13+11'
    }
    if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
    if (!$env:ANDROID_HOME -and (Test-Path -LiteralPath 'D:\Android\Sdk')) {
        $env:ANDROID_HOME = 'D:\Android\Sdk'
    }

    if ($Game -eq 'all') {
        $task = 'releaseAll'
    } elseif ($Game -eq 'hub' -or $Game -eq 'TVGames') {
        $task = ':hub:assembleRelease'
    } else {
        $games = Get-ChildItem -Path 'games\*\game.json' -File | ForEach-Object { $_.Directory.Name }
        if ($Game -cnotmatch '^TV[A-Za-z0-9]+$' -or $games -cnotcontains $Game) {
            throw "Unknown game. Choose all, hub, or $($games -join ', ')."
        }
        $task = ":$($Game):assembleRelease"
    }
    $options = @($task, '--console=plain')
    if ($DryRun) { $options += '--dry-run' }
    & .\gradlew.bat @options
    if ($LASTEXITCODE -ne 0) { throw "Release failed ($LASTEXITCODE)." }
} finally {
    Pop-Location
}

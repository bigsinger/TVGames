[CmdletBinding()]
param(
    [ValidatePattern('^(all|TV[a-zA-Z0-9]+(-[0-9]+){0,2})$')]
    [string[]]$Case=@('all'),
    [string]$Serial='emulator-5554',
    [switch]$BuildOnly
)
$ErrorActionPreference='Stop'
$root=Split-Path -Parent $PSScriptRoot
$env:TEMP='E:\temp\TVGames'
$env:TMP=$env:TEMP
$run=Join-Path $env:TEMP ('play-'+(Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
$copy=Join-Path $run 'source'
$utf8=[Text.UTF8Encoding]::new($false)
$oldEncoding=[Console]::OutputEncoding
[Console]::OutputEncoding=$utf8
if ($env:JAVA17_HOME) {$env:JAVA_HOME=$env:JAVA17_HOME}
elseif (Test-Path 'D:\Java\jdk-17.0.13+11\bin\javac.exe') {$env:JAVA_HOME='D:\Java\jdk-17.0.13+11'}
if (!$env:ANDROID_HOME -and (Test-Path 'D:\Android\Sdk')) {$env:ANDROID_HOME='D:\Android\Sdk'}
function Edit-ReplayFile([string]$File,[string]$Before,[string]$After) {
    $filePath=Join-Path $copy $File
    $text=[IO.File]::ReadAllText($filePath)
    if (!$text.Contains($Before)) {throw "Update test adapter for $File"}
    [IO.File]::WriteAllText($filePath,$text.Replace($Before,$After),$utf8)
}
Push-Location -LiteralPath $root
try {
    if (!$BuildOnly) {
        $api=adb -s $Serial shell getprop ro.build.version.sdk
        if ($LASTEXITCODE -ne 0 -or [int]$api -lt 26) {throw 'Window PixelCopy requires API 26+'}
    }
    New-Item -Path $copy -ItemType Directory | Out-Null
    # Only the copy receives the test package name, instrumentation and audio counters.
    $sources=git -c core.quotepath=false ls-files --cached --others --exclude-standard -- gradle gradlew.bat gradle.properties settings.gradle build.gradle arcade games hub
    if($LASTEXITCODE -ne 0){throw 'Cannot enumerate TVGames sources'}
    foreach ($path in $sources) {
        if ($path -match '(^|/)(build|\.gradle)/' -or !(Test-Path -LiteralPath $path -PathType Leaf)) {continue}
        $target=Join-Path $copy $path
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($target)) | Out-Null
        [IO.File]::Copy((Resolve-Path -LiteralPath $path).Path,$target)
    }
    $app='com.bigsinger.tvgames.rehearsal'
    Edit-ReplayFile hub/build.gradle "applicationId 'com.bigsinger.tvgames'" "applicationId '$app'"
    $tag='<instrumentation android:name="com.bigsinger.tvgames.Trial" android:targetPackage="'+$app+'"/>'
    Edit-ReplayFile hub/src/main/AndroidManifest.xml '<application ' ($tag+'<application ')
    foreach ($category in @('LAUNCHER','LEANBACK_LAUNCHER')) {
        Edit-ReplayFile hub/src/main/AndroidManifest.xml "android.intent.category.$category" "com.bigsinger.test.$category"
    }
    $meter='((java.util.List<Integer>)System.getProperties().get("trial.sounds")).add('
    $play='audio.play(sounds[id],gain,gain,id==6||id==7?4:id>=3?2:1,0,rate)'
    Edit-ReplayFile arcade/src/main/java/com/bigsinger/arcade/Deck.java ($play+';') ($meter+$play+'>0?id:-1);')
    $play='sounds.play(clips[sound],volume,volume,1,0,1)'
    Edit-ReplayFile games/TVTank/game/src/main/java/com/bigsinger/tvtank/TankView.java ($play+';') ($meter+$play+'>0?sound:-1);')
    $assets=Join-Path $copy 'hub/src/main/assets'
    [IO.Directory]::CreateDirectory($assets) | Out-Null
    Copy-Item -LiteralPath tools/device/Trial.java -Destination (Join-Path $copy 'hub/src/main/java/com/bigsinger/tvgames/')
    Copy-Item -LiteralPath tools/device/moves.txt -Destination $assets
    $tests=[IO.File]::ReadAllText((Join-Path $copy 'games/TVSokoban/game/src/test/java/com/bigsinger/tvsokoban/PlayTest.java'))
    $routes=@([regex]::Matches($tests,'"([0123]{4,})"')| Select-Object -Skip 27 |ForEach-Object {$_.Groups[1].Value})
    if($routes.Count -ne 36){throw 'Check warehouse route definitions'}
    [IO.File]::WriteAllLines((Join-Path $assets 'warehouse.txt'),[string[]]$routes,$utf8)
    Set-Location -LiteralPath $copy
    & .\gradlew.bat :hub:packageRelease --max-workers=5 --console=plain *> "$run\build.log"
    if($LASTEXITCODE -ne 0){throw "Build failed. $run\build.log"}
    $apk=Get-ChildItem hub/build/outputs/apk/release/TVGames-release-*.apk |Select-Object -First 1
    if ($BuildOnly) {Write-Output $apk.FullName;return}
    adb -s $Serial install -r $apk.FullName
    if($LASTEXITCODE -ne 0){throw 'Test package installation failed'}
    $frames=@{}
    $count=0
    $complete=$false
    $log=Join-Path $run 'log.txt'
    $filters=$Case -join ','
    adb -s $Serial shell am instrument -w -r -e match $filters "$app/com.bigsinger.tvgames.Trial" |ForEach-Object {
        $line=($_ -replace '^INSTRUMENTATION_STATUS: stream=','').Trim()
        if ($line -match '^pic ([a-zA-Z0-9-]+) (.+)$') {
            $id=$Matches[1]
            if(!$frames.ContainsKey($id)){$frames[$id]=[Text.StringBuilder]::new()}
            [void]$frames[$id].Append($Matches[2])
        } elseif($line -and !$line.StartsWith('INSTRUMENTATION_STATUS_CODE:')){
            if ($line.StartsWith('frame ')) {
                foreach ($id in $frames.Keys) {
                    [IO.File]::WriteAllBytes("$run\$id.jpg",[Convert]::FromBase64String($frames[$id].ToString()))
                }
                $frames.Clear()
            }
            if ($line.StartsWith('done ')) {$count++;Write-Output $line}
            if ($line -eq 'INSTRUMENTATION_CODE: -1') {$complete=$true}
            [IO.File]::AppendAllText($log,$line+[Environment]::NewLine,$utf8)
        }
    }
    if($LASTEXITCODE -ne 0 -or !$complete -or !$count){throw "Check device log $log"}
    Write-Output "Completed $count. Captures and log in $run"
} finally {
    Pop-Location
    [Console]::OutputEncoding=$oldEncoding
}

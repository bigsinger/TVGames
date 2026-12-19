# 在 Release 编译后运行，使用 JDK 17。无需连接设备。
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath (Split-Path -Parent $PSScriptRoot)
try {
    $output = 'E:\temp\TVGames\logic'
    New-Item -ItemType Directory -Force -Path $output | Out-Null
    $classes = 'build/intermediates/javac/release/compileReleaseJavaWithJavac/classes'
    $cp = @($output,"arcade/$classes")
    $games = @()
    foreach ($item in Get-ChildItem 'games/*/game.json' | Sort-Object FullName) {
        $spec = Get-Content -Raw -Encoding UTF8 $item.FullName | ConvertFrom-Json
        if (!$spec.arcade) { continue }
        $cp += "$($item.Directory.FullName)/game/$classes"
        $games += $spec.namespace
    }
    $classpath = $cp -join [IO.Path]::PathSeparator
    javac -encoding UTF-8 -cp $classpath -d $output tools/ArcadeCheck.java
    if ($LASTEXITCODE) { throw 'ArcadeCheck compilation failed' }
    java '-Dfile.encoding=UTF-8' -Xmx512m -cp $classpath ArcadeCheck @games
    if ($LASTEXITCODE) { throw 'ArcadeCheck failed' }
} finally {
    Pop-Location
}

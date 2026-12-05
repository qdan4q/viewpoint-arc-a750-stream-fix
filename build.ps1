param(
    [Parameter(Mandatory)]
    [string]$ZombieBuddyJar
)

$ErrorActionPreference = 'Stop'
$dependency = (Resolve-Path -LiteralPath $ZombieBuddyJar).Path
$classes = Join-Path $PSScriptRoot 'build\classes'
$mod = Join-Path $PSScriptRoot 'build\Viewpoint_ArcA750_StreamFix'
$client = Join-Path $mod '42\media\java\client'
$null = New-Item -ItemType Directory -Force $classes, $client, "$mod\common"
$sources = @(Get-ChildItem "$PSScriptRoot\src" -Recurse -Filter '*.java' | ForEach-Object FullName)
& javac --release 25 -cp $dependency -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
& jar cf "$client\Viewpoint_ArcA750_StreamFix.jar" -C $classes arc_a750_stream
if ($LASTEXITCODE -ne 0) { throw 'JAR creation failed.' }
Copy-Item "$PSScriptRoot\mod\42\mod.info" "$mod\42\mod.info" -Force
Write-Output $mod

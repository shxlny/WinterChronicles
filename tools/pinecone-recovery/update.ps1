param(
    [string]$Folder,
    [string]$Mode = 'Install',
    [string]$Instance,
    [int]$ScreenWidth = 0,
    [int]$ScreenHeight = 0
)

$ErrorActionPreference = 'Stop'
$utf8 = [Text.UTF8Encoding]::new($false)
if (-not $Instance) {
    $Instance = Join-Path $env:APPDATA 'ElyPrismLauncher/instances/WinterChronicles-0.5.1-Pinecone-READY'
    $directory = [IO.DirectoryInfo]::new($Folder)
    foreach ($candidate in $directory, $directory.Parent) {
        if ($candidate -and [IO.File]::Exists((Join-Path $candidate.FullName 'mmc-pack.json'))) {
            $Instance = $candidate.FullName
            break
        }
    }
}
$Instance = [IO.Path]::GetFullPath($Instance).TrimEnd([IO.Path]::DirectorySeparatorChar)
$game = Join-Path $Instance '.minecraft'
$config = Join-Path $Instance 'instance.cfg'
$options = Join-Path $game 'options.txt'
$old = Join-Path $game 'mods/WinterChronicles-0.5.1.jar'
$new = Join-Path $game 'mods/WinterChronicles-0.6.0.jar'
$backup = Join-Path $Instance ('WinterChronicles-backups/' + [DateTime]::Now.ToString('yyyyMMdd-HHmmss-fff'))
$changes = [ordered]@{}

function Set-WinterOption([string]$Text, [string]$Key, [string]$Value, [string]$Separator) {
    $pattern = '(?m)^' + [regex]::Escape($Key + $Separator) + '[^\r\n]*'
    $line = $Key + $Separator + $Value
    if ($Text -match $pattern) {
        return [regex]::Replace($Text, $pattern, $line.Replace('$', '$$'))
    }
    if ($Separator -eq '=' -and $Text -match '(?m)^\[General\]\r?$') {
        return $Text.Insert($Text.IndexOf('[General]') + 9, "`r`n" + $line)
    }
    return $line + "`r`n" + $Text
}

function Get-WinterJvmArgs([string]$Settings) {
    if ($Settings -match '(?m)^JvmArgs=([^\r\n]*)') {
        $value = $Matches[1].Trim()
        if ($value.StartsWith('"') -and $value.EndsWith('"')) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        return $value
    }
    return ''
}

if (-not [IO.File]::Exists($config) -or (-not [IO.File]::Exists($old) -and -not [IO.File]::Exists($new))) {
    throw "WinterChronicles 0.5.1 or 0.6.0 missing at $Instance. Copy the extracted update folder into the instance beside mmc-pack.json."
}
if ($env:OS -eq 'Windows_NT' -and (Get-Process -Name 'pineconemc','elyprismlauncher' -ErrorAction SilentlyContinue)) {
    throw 'Close PineconeMC before updating.'
}
if ($Mode -eq 'Install') {
    $changes[$new] = [IO.File]::ReadAllBytes((Join-Path $Folder 'WinterChronicles-0.6.0.jar'))
    $book = [IO.File]::ReadAllBytes((Join-Path $Folder 'DefaultQuests.json'))
    $changes[(Join-Path $game 'config/betterquesting/DefaultQuests.json')] = $book
    if ([IO.File]::Exists($old)) { $changes[$old] = $null }
    $saves = Join-Path $game 'saves'
    if ([IO.Directory]::Exists($saves)) {
        foreach ($world in [IO.Directory]::GetDirectories($saves)) {
            $db = Join-Path $world 'betterquesting/QuestDatabase.json'
            if (-not [IO.File]::Exists($db)) { continue }
            $data = [IO.File]::ReadAllText($db) | ConvertFrom-Json
            $settings = $data.'questSettings:10'.'betterquesting:10'
            $quests = $data.'questDatabase:9'
            if ($settings.'pack_name:8' -eq 'WinterChronicles' -and $settings.'pack_version:3' -eq 4 -and
                -not $settings.'editMode:1' -and @($quests.PSObject.Properties).Count -eq 208 -and
                $quests.'0:10'.'properties:10'.'betterquesting:10'.'name:8' -eq 'У окна') {
                $changes[$db] = $book
                Write-Host "Updating quest definitions: $world"
            }
        }
    }
}
$settingsText = [IO.File]::ReadAllText($config)
$gameText = ''
if ([IO.File]::Exists($options)) { $gameText = [IO.File]::ReadAllText($options) }
$borderless = $Mode -ne 'Window'
if ($borderless -and ($ScreenWidth -le 0 -or $ScreenHeight -le 0)) {
    Add-Type -Namespace WinterChronicles -Name Display -MemberDefinition @'
[System.Runtime.InteropServices.DllImport("user32.dll")]
public static extern bool SetProcessDPIAware();
'@
    [void][WinterChronicles.Display]::SetProcessDPIAware()
    Add-Type -AssemblyName System.Windows.Forms
    $display = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
    $ScreenWidth = $display.Width
    $ScreenHeight = $display.Height
}
if (-not $borderless) {
    $ScreenWidth = 854
    $ScreenHeight = 480
}
$argsText = Get-WinterJvmArgs $settingsText
if ($settingsText -notmatch '(?m)^OverrideJavaArgs=true\r?$') {
    $globalConfig = [IO.Path]::Combine([IO.Directory]::GetParent($Instance).Parent.FullName, 'elyprismlauncher.cfg')
    if ([IO.File]::Exists($globalConfig)) { $argsText = Get-WinterJvmArgs ([IO.File]::ReadAllText($globalConfig)) }
}
$argsText = ($argsText -replace '(?<!\S)-Dorg\.lwjgl\.opengl\.Window\.undecorated=\S+', '').Trim()
if ($borderless) {
    if ($argsText -notmatch '-Dsun.java2d.dpiaware=') { $argsText += ' -Dsun.java2d.dpiaware=true' }
    $argsText = ($argsText + ' -Dorg.lwjgl.opengl.Window.undecorated=true').Trim()
}
if ($argsText.Contains('=')) { $argsText = '"' + $argsText + '"' }
$window = @{OverrideWindow='true'; LaunchMaximized='false'; MinecraftWinWidth=$ScreenWidth;
    MinecraftWinHeight=$ScreenHeight; OverrideJavaArgs='true'; JvmArgs=$argsText}
foreach ($key in $window.Keys) { $settingsText = Set-WinterOption $settingsText $key $window[$key] '=' }
foreach ($key in 'overrideWidth','overrideHeight') { $gameText = Set-WinterOption $gameText $key '0' ':' }
$gameText = Set-WinterOption $gameText 'fullscreen' 'false' ':'
$changes[$options] = $utf8.GetBytes($gameText)
$changes[$config] = $utf8.GetBytes($settingsText)

# Keep a backup of each changed file, including the previous book and its separate progress.
$lock = [IO.File]::Open((Join-Path $Instance 'WinterChronicles-update.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
$previous = @{}
$written = [Collections.Generic.List[string]]::new()
try {
    foreach ($path in $changes.Keys) {
        if (-not [IO.File]::Exists($path)) { continue }
        $copy = Join-Path $backup $path.Substring($Instance.Length + 1)
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($copy)) | Out-Null
        [IO.File]::Copy($path, $copy)
        $previous[$path] = $copy
        if ([IO.Path]::GetFileName($path) -eq 'QuestDatabase.json') {
            $progress = Join-Path ([IO.Path]::GetDirectoryName($path)) 'QuestProgress.json'
            if ([IO.File]::Exists($progress)) {
                [IO.File]::Copy($progress, (Join-Path ([IO.Path]::GetDirectoryName($copy)) 'QuestProgress.json'))
            }
        }
    }
    foreach ($path in $changes.Keys) {
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($path)) | Out-Null
        $written.Add($path)
        if ($null -eq $changes[$path]) {
            [IO.File]::Delete($path)
        } else {
            [IO.File]::WriteAllBytes($path, $changes[$path])
        }
    }
} catch {
    foreach ($path in $written) {
        if ($previous.ContainsKey($path)) {
            [IO.File]::Copy($previous[$path], $path, $true)
        } elseif ([IO.File]::Exists($path)) {
            [IO.File]::Delete($path)
        }
    }
    throw
} finally {
    $lock.Dispose()
}
Write-Host "OK: WinterChronicles ($Mode) - ${ScreenWidth}x${ScreenHeight}. Backup: $backup"

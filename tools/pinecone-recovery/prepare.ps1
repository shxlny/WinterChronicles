param([Parameter(Mandatory = $true)][string]$KitFolder)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$KitFolder = [IO.Path]::GetFullPath($KitFolder)
$IndexPath = Join-Path $KitFolder 'downloads.json'
$TemplatePath = Join-Path $KitFolder 'profile-template.zip'
$Index = Get-Content -LiteralPath $IndexPath -Raw -Encoding UTF8 | ConvertFrom-Json
$Cache = Join-Path $KitFolder 'downloads'
[IO.Directory]::CreateDirectory($Cache) | Out-Null

function Test-GameDownload($Path, $Entry) {
    if (-not [IO.File]::Exists($Path)) { return $false }
    $length = (Get-Item -LiteralPath $Path).Length
    if ($length -ne $Entry.fileSize) { return $false }
    return (Get-FileHash -LiteralPath $Path -Algorithm SHA512).Hash -eq $Entry.hashes.sha512
}

function Save-GameDownload($Entry, $Destination) {
    if (Test-GameDownload $Destination $Entry) { return }
    $source = [Uri]$Entry.downloads[0]
    $hosts = @('edge.forgecdn.net', 'chickenbones.net')
    if ($source.Scheme -ne 'https' -or $source.Host -notin $hosts) {
        throw "Unexpected download source: $source"
    }
    $pending = $Destination + '.' + [Guid]::NewGuid().ToString('N') + '.partial'
    try {
        for ($attempt = 1; $attempt -le 2; $attempt++) {
            try {
                Invoke-WebRequest -Uri $source -UseBasicParsing -TimeoutSec 75 -OutFile $pending -UserAgent 'WinterChronicles-Pinecone-Recovery/0.5.1'
                if (-not (Test-GameDownload $pending $Entry)) {
                    throw "Size or SHA-512 did not match for $($Entry.path)"
                }
                Copy-Item -LiteralPath $pending -Destination $Destination -Force
                return
            } catch {
                if ($attempt -eq 2) { throw "Download failed for $($Entry.path): $($_.Exception.Message)" }
            }
        }
    } finally {
        if ([IO.File]::Exists($pending)) { [IO.File]::Delete($pending) }
    }
}

$Stage = Join-Path ([IO.Path]::GetTempPath()) ('WinterChronicles-' + [Guid]::NewGuid().ToString('N'))
try {
    [IO.Compression.ZipFile]::ExtractToDirectory($TemplatePath, $Stage)
    $total = $Index.files.Count
    $i = 0
    foreach ($file in $Index.files) {
        if ($file.path -notmatch '^mods/(?:1\.7\.10/)?([^/\\:]+\.jar)$') {
            throw "Invalid mod path: $($file.path)"
        }
        $name = $Matches[1]
        $output = Join-Path $Stage (Join-Path '.minecraft' $file.path)
        $cached = Join-Path $Cache $name
        $i++
        Write-Host "[$i/$total] $name"
        Save-GameDownload $file $cached
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($output)) | Out-Null
        Copy-Item -LiteralPath $cached -Destination $output
    }

    $basename = 'WinterChronicles-0.5.1-Pinecone-READY'
    $result = Join-Path $KitFolder ($basename + '.zip')
    $suffix = 2
    while ([IO.File]::Exists($result)) {
        $result = Join-Path $KitFolder ($basename + '-' + $suffix + '.zip')
        $suffix++
    }
    [IO.Compression.ZipFile]::CreateFromDirectory($Stage, $result)
    Write-Host ''
    Write-Host "Ready to import in Pinecone MC: $result"
} finally {
    if ([IO.Directory]::Exists($Stage)) { [IO.Directory]::Delete($Stage, $true) }
}

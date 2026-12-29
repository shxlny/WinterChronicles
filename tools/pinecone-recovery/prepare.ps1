param([Parameter(Mandatory = $true)][string]$KitFolder)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Net.Http

if ($PSVersionTable.PSEdition -eq 'Desktop') {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
}

$KitFolder = [IO.Path]::GetFullPath($KitFolder)
$IndexPath = Join-Path $KitFolder 'downloads.json'
$TemplatePath = Join-Path $KitFolder 'profile-template.zip'
$Index = [IO.File]::ReadAllText($IndexPath) | ConvertFrom-Json
$Cache = Join-Path $KitFolder 'downloads'
[IO.Directory]::CreateDirectory($Cache) | Out-Null

function Test-GameDownload($Path, $Entry) {
    if (-not [IO.File]::Exists($Path)) { return $false }
    $stream = [IO.File]::OpenRead($Path)
    try {
        if ($stream.Length -ne $Entry.fileSize) { return $false }
        $sha512 = [Security.Cryptography.SHA512]::Create()
        try {
            $digest = [BitConverter]::ToString($sha512.ComputeHash($stream)).Replace('-', '')
            return $digest -eq $Entry.hashes.sha512
        } finally {
            $sha512.Dispose()
        }
    } finally {
        $stream.Dispose()
    }
}

function Save-GameDownload($Entry, $Destination, $Client) {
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
                # Keep mod filenames out of PowerShell's path provider. Some include [ and ].
                [byte[]]$content = $Client.GetByteArrayAsync($source).GetAwaiter().GetResult()
                [IO.File]::WriteAllBytes($pending, $content)
                if (-not (Test-GameDownload $pending $Entry)) {
                    throw "Size or SHA-512 did not match for $($Entry.path)"
                }
                [IO.File]::Copy($pending, $Destination, $true)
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
$Client = [Net.Http.HttpClient]::new()
try {
    $Client.Timeout = [TimeSpan]::FromSeconds(75)
    $Client.DefaultRequestHeaders.UserAgent.ParseAdd('WinterChronicles-Pinecone-Recovery/2')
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
        Save-GameDownload $file $cached $Client
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($output)) | Out-Null
        [IO.File]::Copy($cached, $output)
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
    $Client.Dispose()
    if ([IO.Directory]::Exists($Stage)) { [IO.Directory]::Delete($Stage, $true) }
}

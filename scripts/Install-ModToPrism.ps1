param(
    [Parameter(Mandatory = $true)]
    [string]$JarDirectory,

    [string]$JarNamePattern = "*.jar",

    [string]$InstanceName = "Ages Of Siege-0.1.0"
)

$resolvedJarDirectory = [System.IO.Path]::GetFullPath($JarDirectory)
$prismRoot = Join-Path $env:APPDATA "PrismLauncher\instances"
$instanceRoot = Join-Path $prismRoot $InstanceName
$modsDirectory = Join-Path $instanceRoot "minecraft\mods"

if (-not (Test-Path -LiteralPath $resolvedJarDirectory)) {
    Write-Error "Build jar directory not found: $resolvedJarDirectory"
    exit 1
}

if (-not (Test-Path -LiteralPath $modsDirectory)) {
    Write-Error "Prism mods folder not found: $modsDirectory"
    exit 1
}

$jar = Get-ChildItem -LiteralPath $resolvedJarDirectory -Filter $JarNamePattern -File |
    Where-Object { $_.Name -notlike '*-sources.jar' } |
    Sort-Object LastWriteTimeUtc -Descending |
    Select-Object -First 1

if ($null -eq $jar) {
    Write-Error "No jar matching '$JarNamePattern' was found in $resolvedJarDirectory"
    exit 1
}

$destination = Join-Path $modsDirectory $jar.Name
Copy-Item -LiteralPath $jar.FullName -Destination $destination -Force
(Get-Item -LiteralPath $destination).LastWriteTime = Get-Date

Write-Host "Installed $($jar.Name) into Prism instance '$InstanceName'."
Write-Host "Target: $destination"

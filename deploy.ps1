param(
    [string]$TomcatHome = 'F:\CNW\Xampp\tomcat',
    [string]$AppName = (Split-Path $PSScriptRoot -Leaf),
    [switch]$BuildOnly
)

$ErrorActionPreference = 'Stop'
$jdkHome = $env:JAVA_HOME
if (-not $jdkHome -or -not (Test-Path -LiteralPath (Join-Path $jdkHome 'bin/javac.exe'))) {
    throw 'JAVA_HOME must point to an installed JDK.'
}
if ($AppName -notmatch '^[A-Za-z0-9_-]+$') {
    throw 'Use a project folder name with letters, numbers, underscores or hyphens.'
}

$webRoot = Join-Path $PSScriptRoot 'WebContent'
$classes = Join-Path $webRoot 'WEB-INF/classes'
$servletApi = Join-Path $TomcatHome 'lib/servlet-api.jar'
if (-not (Test-Path -LiteralPath $servletApi)) {
    throw "Cannot find $servletApi. Check the TomcatHome parameter."
}
$sources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName)
if ($sources.Count -eq 0) { throw 'No Java source files found in src.' }

# Remove old compiled classes so renamed or deleted source files are not deployed.
$projectRoot = [System.IO.Path]::GetFullPath($PSScriptRoot).TrimEnd('\') + '\'
$classes = [System.IO.Path]::GetFullPath($classes)
if (-not $classes.StartsWith($projectRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw 'The classes folder must be inside this project.'
}
if (Test-Path -LiteralPath $classes) {
    if ((Get-Item -LiteralPath $classes).Attributes -band [System.IO.FileAttributes]::ReparsePoint) {
        throw 'The classes folder must not be a symbolic link or junction.'
    }
    Remove-Item -LiteralPath $classes -Recurse -Force
}
New-Item -ItemType Directory -Path $classes -Force | Out-Null

$compilerOptions = @('--release', '8')
$compilerVersion = (& (Join-Path $jdkHome 'bin/javac.exe') -version 2>&1 | Out-String)
if ($compilerVersion -match 'javac 1\.8\.') { $compilerOptions = @('-source', '8', '-target', '8') }
$classpath = $servletApi + ';' + (Join-Path $webRoot 'WEB-INF/lib/*')
& (Join-Path $jdkHome 'bin/javac.exe') @compilerOptions -encoding UTF-8 -cp $classpath -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }

# Copy package resources (database.properties) beside the compiled DAO.
$sourceRoot = Join-Path $PSScriptRoot 'src'
Get-ChildItem -LiteralPath $sourceRoot -Recurse -File | Where-Object { $_.Extension -ne '.java' } | ForEach-Object {
    $relative = $_.FullName.Substring($sourceRoot.Length).TrimStart('\')
    $resourceTarget = Join-Path $classes $relative
    New-Item -ItemType Directory -Path (Split-Path $resourceTarget -Parent) -Force | Out-Null
    Copy-Item -LiteralPath $_.FullName -Destination $resourceTarget -Force
}

$war = Join-Path $PSScriptRoot ($AppName + '.war')
& (Join-Path $jdkHome 'bin/jar.exe') cf $war -C $webRoot .
if ($LASTEXITCODE -ne 0) { throw 'WAR packaging failed.' }
Write-Output "Built: $war"

if (-not $BuildOnly) {
    $webapps = Join-Path $TomcatHome 'webapps'
    if (-not (Test-Path -LiteralPath $webapps -PathType Container)) {
        throw "Cannot find $webapps."
    }
    Copy-Item -LiteralPath $war -Destination (Join-Path $webapps ($AppName + '.war')) -Force
    Write-Output "Deployed. With Tomcat running, open http://localhost:8080/$AppName/"
}

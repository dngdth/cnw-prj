param(
    [string]$MySqlHome = 'F:\CNW\Xampp\mysql',
    [string]$User = 'root',
    [switch]$AskPassword
)
$ErrorActionPreference = 'Stop'
$mysql = Join-Path $MySqlHome 'bin/mysql.exe'
$sqlFile = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../database/cineverse.sql')).Replace('\', '/')
if (-not (Test-Path -LiteralPath $mysql)) { throw "Cannot find $mysql" }
$options = @('--default-character-set=utf8mb4', '-u', $User)
if ($AskPassword) { $options += '-p' }
& $mysql @options -e "source $sqlFile"
if ($LASTEXITCODE -ne 0) { throw 'Database setup failed. Check that MySQL is running.' }
Write-Output 'Database cineverse is ready. Existing movie records are preserved.'

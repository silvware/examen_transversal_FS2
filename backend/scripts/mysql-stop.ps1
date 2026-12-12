# Apaga MySQL portable de forma ordenada.
# Uso: powershell -ExecutionPolicy Bypass -File backend/scripts/mysql-stop.ps1

$ErrorActionPreference = 'Stop'

$proyecto = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
$bin = Join-Path $proyecto '.mysql\server\bin'

& (Join-Path $bin 'mysqladmin.exe') -u root --skip-password -h 127.0.0.1 -P 3306 shutdown

if ($LASTEXITCODE -eq 0) {
    Write-Host 'MySQL se apagó correctamente.'
} else {
    throw 'No se pudo apagar MySQL. Puede que ya estuviera apagado.'
}

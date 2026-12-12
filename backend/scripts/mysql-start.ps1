# Arranca MySQL portable si todavía no está escuchando.
# Uso: powershell -ExecutionPolicy Bypass -File backend/scripts/mysql-start.ps1

$ErrorActionPreference = 'Stop'

$proyecto = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
$mysql = Join-Path $proyecto '.mysql'
$servidor = Join-Path $mysql 'server'
$datos = Join-Path $mysql 'data'
$bin = Join-Path $servidor 'bin'
$puerto = 3306

if (-not (Test-Path (Join-Path $datos 'mysql'))) {
    throw 'MySQL todavía no está inicializado. Ejecuta primero mysql-setup.ps1.'
}

$escuchando = Test-NetConnection -ComputerName '127.0.0.1' -Port $puerto `
    -InformationLevel Quiet -WarningAction SilentlyContinue

if ($escuchando) {
    Write-Host 'MySQL ya estaba encendido en el puerto 3306.'
    exit 0
}

Start-Process -FilePath (Join-Path $bin 'mysqld.exe') `
    -ArgumentList "--basedir=$servidor", "--datadir=$datos", `
    "--port=$puerto", "--bind-address=127.0.0.1", `
    "--log-error=$mysql\mysql-error.log" `
    -WindowStyle Hidden

for ($intento = 1; $intento -le 30; $intento++) {
    Start-Sleep -Seconds 2
    $listo = Test-NetConnection -ComputerName '127.0.0.1' -Port $puerto `
        -InformationLevel Quiet -WarningAction SilentlyContinue
    if ($listo) {
        Write-Host 'MySQL está encendido en el puerto 3306.'
        exit 0
    }
}

throw 'MySQL no respondió. Revisa .mysql\mysql-error.log.'

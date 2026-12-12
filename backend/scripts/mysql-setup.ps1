# Prepara MySQL portable la primera vez: extrae, inicializa, arranca
# y crea la base de datos "pasteleria" con su usuario.
# Uso: powershell -ExecutionPolicy Bypass -File backend/scripts/mysql-setup.ps1

$ErrorActionPreference = 'Stop'

$proyecto = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
$mysql = Join-Path $proyecto '.mysql'
$servidor = Join-Path $mysql 'server'
$datos = Join-Path $mysql 'data'
$bin = Join-Path $servidor 'bin'
$puerto = 3306

if (-not (Test-Path (Join-Path $bin 'mysqld.exe'))) {
    throw "No se encontró MySQL en $servidor. Descarga y extrae mysql-8.4.13.1-winx64.zip dentro de .mysql\server."
}

if (-not (Test-Path (Join-Path $datos 'mysql'))) {
    Write-Host 'Inicializando la carpeta de datos de MySQL...'
    New-Item -ItemType Directory -Force $datos | Out-Null

    & (Join-Path $bin 'mysqld.exe') `
        "--initialize-insecure" `
        "--basedir=$servidor" `
        "--datadir=$datos"

    if ($LASTEXITCODE -ne 0) {
        throw 'No se pudo inicializar MySQL.'
    }
}

$escuchando = Test-NetConnection -ComputerName '127.0.0.1' -Port $puerto `
    -InformationLevel Quiet -WarningAction SilentlyContinue

if (-not $escuchando) {
    Write-Host 'Arrancando MySQL...'
    Start-Process -FilePath (Join-Path $bin 'mysqld.exe') `
        -ArgumentList "--basedir=$servidor", "--datadir=$datos", `
        "--port=$puerto", "--bind-address=127.0.0.1", `
        "--log-error=$mysql\mysql-error.log" `
        -WindowStyle Hidden

    for ($intento = 1; $intento -le 30; $intento++) {
        Start-Sleep -Seconds 2
        $listo = Test-NetConnection -ComputerName '127.0.0.1' -Port $puerto `
            -InformationLevel Quiet -WarningAction SilentlyContinue
        if ($listo) { break }
    }
}

$listo = Test-NetConnection -ComputerName '127.0.0.1' -Port $puerto `
    -InformationLevel Quiet -WarningAction SilentlyContinue

if (-not $listo) {
    throw "MySQL no respondió en el puerto $puerto. Revisa .mysql\mysql-error.log."
}

Write-Host 'Creando base de datos y usuario...'
& (Join-Path $bin 'mysql.exe') -u root --skip-password -h 127.0.0.1 -P $puerto -e @"
CREATE DATABASE IF NOT EXISTS pasteleria
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'pasteleria'@'localhost' IDENTIFIED BY 'pasteleria';
CREATE USER IF NOT EXISTS 'pasteleria'@'127.0.0.1' IDENTIFIED BY 'pasteleria';
GRANT ALL PRIVILEGES ON pasteleria.* TO 'pasteleria'@'localhost';
GRANT ALL PRIVILEGES ON pasteleria.* TO 'pasteleria'@'127.0.0.1';
FLUSH PRIVILEGES;
"@ 2>$null

$codigo = $LASTEXITCODE
if ($codigo -ne 0) {
    throw 'No se pudo crear la base de datos ni el usuario.'
}

Write-Host 'Listo. MySQL está escuchando en 127.0.0.1:3306 y la base "pasteleria" está creada.'

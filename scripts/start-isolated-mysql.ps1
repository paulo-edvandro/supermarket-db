param([string]$MySqlHome = 'C:\Program Files\MySQL\MySQL Server 8.0')
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$localRoot = Join-Path $projectRoot '.local-mysql'
$server = Join-Path $MySqlHome 'bin\mysqld.exe'
if (-not (Test-Path -LiteralPath $server)) { throw 'Informe -MySqlHome com o MySQL ja instalado.' }
if (Test-Path -LiteralPath $localRoot) { throw 'Diretorio isolado ja existe. Use o comando de reinicio documentado; nunca reinicialize os dados.' }
$listener = New-Object System.Net.Sockets.TcpClient
try { $listener.Connect('127.0.0.1',3307); throw 'Porta 3307 ocupada. Nenhum servidor iniciado.' }
catch [System.Net.Sockets.SocketException] { } finally { $listener.Dispose() }
New-Item -ItemType Directory -Path $localRoot | Out-Null
$dataPath = (Join-Path $localRoot 'data').Replace('\','/')
$basePath = $MySqlHome.Replace('\','/')
$configPath = Join-Path $localRoot 'server.ini'
$utf8 = New-Object System.Text.UTF8Encoding($false)
$configText = @"
[mysqld]
basedir="$basePath"
datadir="$dataPath"
port=3307
bind-address=127.0.0.1
mysqlx=0
innodb_buffer_pool_size=64M
performance_schema=OFF
max_connections=10
table_open_cache=128
temptable_max_ram=32M
tmp_table_size=16M
max_heap_table_size=16M
skip-log-bin
"@
[System.IO.File]::WriteAllText($configPath,$configText,$utf8)
& $server "--defaults-file=$configPath" --initialize-insecure --console
if ($LASTEXITCODE -ne 0) { throw 'Inicializacao falhou. Revise o diretorio isolado; nenhum dado sera apagado automaticamente.' }
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$appPassword = [BitConverter]::ToString($bytes).Replace('-','')
$rng.GetBytes($bytes)
$adminPassword = [BitConverter]::ToString($bytes).Replace('-','')
$rng.Dispose()
$initPath = Join-Path $localRoot 'bootstrap.sql'
$initSql = @"
ALTER USER 'root'@'localhost' IDENTIFIED BY '$adminPassword';
CREATE USER 'supermarket_app'@'localhost' IDENTIFIED WITH caching_sha2_password BY '$appPassword';
GRANT ALL PRIVILEGES ON supermarket_av3_small.* TO 'supermarket_app'@'localhost';
GRANT ALL PRIVILEGES ON supermarket_av3_medium.* TO 'supermarket_app'@'localhost';
GRANT ALL PRIVILEGES ON supermarket_av3_full.* TO 'supermarket_app'@'localhost';
"@
[System.IO.File]::WriteAllText($initPath,$initSql,$utf8)
$envPath = Join-Path $projectRoot '.env.isolated'
if (Test-Path -LiteralPath $envPath) { throw '.env.isolated existente; recusado sobrescrever.' }
[System.IO.File]::WriteAllText($envPath,"DB_HOST=localhost`nDB_PORT=3307`nDB_USER=supermarket_app`nDB_PASSWORD=$appPassword`nDB_SSL_MODE=REQUIRED`nSEED=20261203`nBATCH_SALES=500`n",$utf8)
[System.IO.File]::WriteAllText((Join-Path $localRoot 'admin.cnf'),"[client]`nuser=root`npassword=$adminPassword`nhost=127.0.0.1`nport=3307`n",$utf8)
$process = Start-Process -FilePath $server -ArgumentList @("--defaults-file=`"$configPath`"","--init-file=`"$initPath`"",'--console') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $localRoot 'stdout.log') -RedirectStandardError (Join-Path $localRoot 'stderr.log')
[System.IO.File]::WriteAllText((Join-Path $localRoot 'process-id.txt'),[string]$process.Id,$utf8)
Write-Output "Instancia isolada solicitada (PID $($process.Id)), porta 3307. Confira .local-mysql/stderr.log e remova bootstrap.sql apos confirmar inicializacao."
Write-Output 'Use $env:SUPERMARKET_ENV_FILE=".env.isolated" antes de executar o Java. Nenhum servico global foi alterado.'

# Creates the local development certificates in certs/ with mkcert and the JDK's keytool.
# Store passwords come from environment variables; nothing this script writes belongs in git.
$ErrorActionPreference = 'Stop'

$certs = Join-Path $PSScriptRoot '..\certs'
$required = @('API_KEYSTORE_PASSWORD', 'VALIDATOR_KEYSTORE_PASSWORD', 'VALIDATOR_CLIENT_KEYSTORE_PASSWORD',
    'ERIZO_TRUSTSTORE_PASSWORD')

foreach ($tool in @('mkcert', 'keytool')) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        throw "$tool is not on the PATH"
    }
}
foreach ($name in $required) {
    if (-not [Environment]::GetEnvironmentVariable($name)) {
        throw "Set the environment variable $name first"
    }
}

New-Item -ItemType Directory -Force -Path $certs | Out-Null
$certs = (Resolve-Path $certs).Path

function New-Keystore([string] $file, [string] $passwordVariable, [string[]] $mkcertArguments) {
    $temporary = Join-Path $certs 'mkcert-temporary.p12'
    & mkcert -pkcs12 -p12-file $temporary @mkcertArguments
    if ($LASTEXITCODE -ne 0) { throw "mkcert failed for $file" }
    $target = Join-Path $certs $file
    Remove-Item -Force -ErrorAction SilentlyContinue $target
    & keytool -importkeystore -noprompt -srckeystore $temporary -srcstoretype PKCS12 -srcstorepass changeit `
        -destkeystore $target -deststoretype PKCS12 `
        -deststorepass ([Environment]::GetEnvironmentVariable($passwordVariable))
    if ($LASTEXITCODE -ne 0) { throw "keytool failed for $file" }
    Remove-Item -Force $temporary
}

& mkcert -install
if ($LASTEXITCODE -ne 0) { throw 'mkcert could not install its local CA' }

New-Keystore 'api-server.p12' 'API_KEYSTORE_PASSWORD' @('localhost', '127.0.0.1', '::1')
New-Keystore 'validator-server.p12' 'VALIDATOR_KEYSTORE_PASSWORD' @('localhost', '127.0.0.1', '::1')
New-Keystore 'api-client.p12' 'VALIDATOR_CLIENT_KEYSTORE_PASSWORD' @('-client', 'tuberculos-vs-plagas-api')

$trustStore = Join-Path $certs 'truststore.p12'
Remove-Item -Force -ErrorAction SilentlyContinue $trustStore
& keytool -importcert -noprompt -alias erizo-dev-ca -file (Join-Path (& mkcert -CAROOT) 'rootCA.pem') `
    -storetype PKCS12 -keystore $trustStore -storepass $env:ERIZO_TRUSTSTORE_PASSWORD
if ($LASTEXITCODE -ne 0) { throw 'keytool could not create the truststore' }

Write-Host "Certificates written to $certs"

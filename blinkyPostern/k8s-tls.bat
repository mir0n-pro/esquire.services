@echo off
rem The postern's TLS for the local k8s loadBalancer edge (set in values\blinky-postern.yaml):
rem   1. a self-signed certificate for blinky.esquire.localhost (and localhost), 30 days
rem   2. the Secret esquire-blinky-postern-tls (kubernetes.io/tls) the chart mounts
rem   3. truststore.p12 -- the certificate alone, for a JDK client (blinky): -Djavax.net.ssl.trustStore=<it>
rem The files stay outside the trees (%LOCALAPPDATA%\esquire\postern-tls), so the key never reaches git.
rem Run again to renew: the Secret is replaced, and the postern takes the new certificate without a restart.
rem Either local k8s shape: the Secret is the same. Needs kubectl and keytool on PATH, and openssl (on PATH or
rem Git for Windows' own).
setlocal

for /f "delims=" %%i in ('kubectl config current-context') do set "CTX=%%i"
if not "%CTX%"=="docker-desktop" (
  echo ERROR: kubectl context is "%CTX%", not "docker-desktop".
  echo Switch with: kubectl config use-context docker-desktop
  exit /b 2
)

set "DIR=%LOCALAPPDATA%\esquire\postern-tls"
if not exist "%DIR%" mkdir "%DIR%"

rem openssl from PATH, or the one Git for Windows ships
set "OPENSSL=openssl"
where openssl >nul 2>&1
if errorlevel 1 set "OPENSSL=%ProgramFiles%\Git\usr\bin\openssl.exe"
if not "%OPENSSL%"=="openssl" if not exist "%OPENSSL%" (
  echo ERROR: no openssl on PATH and none at %OPENSSL%
  exit /b 2
)

rem a config of its own: OPENSSL_CONF may point at another program's file
> "%DIR%\openssl.cnf" echo [req]
>> "%DIR%\openssl.cnf" echo distinguished_name=dn
>> "%DIR%\openssl.cnf" echo [dn]
set "OPENSSL_CONF=%DIR%\openssl.cnf"
"%OPENSSL%" req -x509 -newkey rsa:2048 -nodes -days 30 -keyout "%DIR%\tls.key" -out "%DIR%\tls.crt" ^
  -subj "/CN=blinky.esquire.localhost" -addext "subjectAltName=DNS:blinky.esquire.localhost,DNS:localhost" >nul 2>&1
if errorlevel 1 (
  echo ERROR: openssl could not make the certificate
  exit /b 1
)

kubectl create secret tls esquire-blinky-postern-tls --cert="%DIR%\tls.crt" --key="%DIR%\tls.key" ^
  --dry-run=client -o yaml | kubectl apply -f -
if errorlevel 1 exit /b 1

rem xxx: NONE protection -- the store holds only the public certificate and is read with no password;
rem keytool still demands a -storepass, which guards nothing here
if exist "%DIR%\truststore.p12" del "%DIR%\truststore.p12"
keytool -J-Dkeystore.pkcs12.certProtectionAlgorithm=NONE -J-Dkeystore.pkcs12.macAlgorithm=NONE ^
  -importcert -noprompt -alias blinky-postern -file "%DIR%\tls.crt" ^
  -keystore "%DIR%\truststore.p12" -storetype PKCS12 -storepass unused >nul
if errorlevel 1 exit /b 1

echo [postern-tls] Secret esquire-blinky-postern-tls applied; truststore: %DIR%\truststore.p12
exit /b 0

@echo off
rem The postern's TLS files, for a test on its own TLS (local k8s loadBalancer edge, or docker by hand):
rem   1. tls.crt, tls.key: a self-signed server certificate for blinky.esquire.localhost (and localhost)
rem   2. truststore.p12: that certificate alone, for a JDK client (blinky): -Djavax.net.ssl.trustStore=<it>
rem   3. ca.crt, ca.key: a test client CA; the postern trusts client certificates it signs (ca.crt)
rem   4. clients\<login>.crt, clients\<login>.key: a client certificate per login id (CN = the login id),
rem      for blinky --cert / --key; and clients\esq-hauberk@mir0n.pro.p12 for the hauberk socket sim,
rem      under postern.keystore.password from hauberk\hauberk.properties
rem All for 30 days. The files stay outside the trees (%LOCALAPPDATA%\esquire\postern-tls), so no key reaches
rem git. Run again to renew all of them. Usage: postern-certs.bat [login ...]  (default: mainadmin merchant
rem esq-hauberk@mir0n.pro). Needs keytool on PATH, and openssl (on PATH or Git for Windows' own).
setlocal

set "DIR=%LOCALAPPDATA%\esquire\postern-tls"
if not exist "%DIR%\clients" mkdir "%DIR%\clients"

set "LOGINS=%*"
if "%LOGINS%"=="" set "LOGINS=mainadmin merchant esq-hauberk@mir0n.pro"
set "HAUBERK_LOGIN=esq-hauberk@mir0n.pro"

rem openssl from PATH, or the one Git for Windows ships
set "OPENSSL=openssl"
where openssl >nul 2>&1
if errorlevel 1 set "OPENSSL=%ProgramFiles%\Git\usr\bin\openssl.exe"
if not "%OPENSSL%"=="openssl" if not exist "%OPENSSL%" (
  echo ERROR: no openssl on PATH and none at %OPENSSL%
  exit /b 2
)

rem the hauberk keystore's password, from hauberk.properties: the one place it is written
set "P12PASS="
for /f "tokens=1,* delims==" %%a in ('findstr /b /c:"postern.keystore.password=" "%~dp0..\hauberk\hauberk.properties"') do set "P12PASS=%%b"
if "%P12PASS%"=="" (
  echo ERROR: no postern.keystore.password in %~dp0..\hauberk\hauberk.properties
  exit /b 2
)

rem a config of its own: OPENSSL_CONF may point at another program's file
> "%DIR%\openssl.cnf" echo [req]
>> "%DIR%\openssl.cnf" echo distinguished_name=dn
>> "%DIR%\openssl.cnf" echo [dn]
> "%DIR%\client.ext" echo extendedKeyUsage=clientAuth
set "OPENSSL_CONF=%DIR%\openssl.cnf"

"%OPENSSL%" req -x509 -newkey rsa:2048 -nodes -days 30 -keyout "%DIR%\tls.key" -out "%DIR%\tls.crt" ^
  -subj "/CN=blinky.esquire.localhost" -addext "subjectAltName=DNS:blinky.esquire.localhost,DNS:localhost" >nul 2>&1
if errorlevel 1 (
  echo ERROR: openssl could not make the server certificate
  exit /b 1
)

rem xxx: NONE protection -- the store holds only the public certificate and is read with no password;
rem keytool still demands a -storepass, which guards nothing here
if exist "%DIR%\truststore.p12" del "%DIR%\truststore.p12"
keytool -J-Dkeystore.pkcs12.certProtectionAlgorithm=NONE -J-Dkeystore.pkcs12.macAlgorithm=NONE ^
  -importcert -noprompt -alias blinky-postern -file "%DIR%\tls.crt" ^
  -keystore "%DIR%\truststore.p12" -storetype PKCS12 -storepass unused >nul
if errorlevel 1 exit /b 1

"%OPENSSL%" req -x509 -newkey rsa:2048 -nodes -days 30 -keyout "%DIR%\ca.key" -out "%DIR%\ca.crt" ^
  -subj "/CN=Esquire test client CA" -addext "basicConstraints=critical,CA:TRUE" ^
  -addext "keyUsage=critical,keyCertSign,cRLSign" >nul 2>&1
if errorlevel 1 (
  echo ERROR: openssl could not make the client CA
  exit /b 1
)

for %%L in (%LOGINS%) do (
  "%OPENSSL%" req -newkey rsa:2048 -nodes -keyout "%DIR%\clients\%%L.key" -out "%DIR%\clients\%%L.csr" ^
    -subj "/CN=%%L" >nul 2>&1
  if errorlevel 1 (
    echo ERROR: openssl could not make the key for %%L
    exit /b 1
  )
  "%OPENSSL%" x509 -req -in "%DIR%\clients\%%L.csr" -CA "%DIR%\ca.crt" -CAkey "%DIR%\ca.key" ^
    -CAcreateserial -days 30 -extfile "%DIR%\client.ext" -out "%DIR%\clients\%%L.crt" >nul 2>&1
  if errorlevel 1 (
    echo ERROR: openssl could not sign the certificate for %%L
    exit /b 1
  )
  del "%DIR%\clients\%%L.csr"
)

if exist "%DIR%\clients\%HAUBERK_LOGIN%.crt" (
  "%OPENSSL%" pkcs12 -export -in "%DIR%\clients\%HAUBERK_LOGIN%.crt" -inkey "%DIR%\clients\%HAUBERK_LOGIN%.key" ^
    -name hauberk -passout env:P12PASS -out "%DIR%\clients\%HAUBERK_LOGIN%.p12" >nul 2>&1
  if errorlevel 1 (
    echo ERROR: openssl could not make the hauberk keystore
    exit /b 1
  )
)

echo [postern-certs] %DIR%: tls.crt tls.key ca.crt truststore.p12; clients: %LOGINS%
exit /b 0

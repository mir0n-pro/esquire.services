@echo off
rem A deposit and then a withdrawal of the same amount on one account, through blinkyPostern,
rem signed in as mainadmin. The balance ends where it started.
rem
rem   blinky-money.bat docker|k8s|k8s-tls|oke [account] [amount]      (default: account 11, amount 5)
rem
rem   docker   -- either compose shape: ws://localhost:7071/socket, Keycloak on localhost:8081
rem   k8s      -- either local k8s shape, the ingress edge: ws://blinky.esquire.localhost/socket, Keycloak
rem               through the ingress
rem   k8s-tls  -- local k8s, the loadBalancer edge: wss://blinky.esquire.localhost:7443/socket, trusting the
rem               certificate from blinkyPostern\k8s-tls.bat
rem   oke      -- OKE through its ingress: wss://blinky.esquire.mir0n.pro/socket, Keycloak on
rem               https://esquire.mir0n.pro; a public certificate, so no truststore and no kubectl context
rem
rem The password is E2E_PASSWORD from explorer2\e2e-test\.env, handed to blinky as BLINKY_PASSWORD.
rem Requires the blinky jar (mvn -q -DskipTests -pl blinky -am package).
setlocal

set "TARGET=%~1"
set "ACCOUNT=%~2"
set "AMOUNT=%~3"
if "%ACCOUNT%"=="" set "ACCOUNT=11"
if "%AMOUNT%"=="" set "AMOUNT=5"
set "KIND=52"
set "LOGIN=mainadmin"

if /i "%TARGET%"=="docker" (
  set "SOCKET=ws://localhost:7071/socket"
  set "TOKEN_URL=http://localhost:8081/kc-auth/realms/esquire/protocol/openid-connect/token"
) else if /i "%TARGET%"=="k8s" (
  set "SOCKET=ws://blinky.esquire.localhost/socket"
  set "TOKEN_URL=http://esquire.localhost/kc-auth/realms/esquire/protocol/openid-connect/token"
) else if /i "%TARGET%"=="k8s-tls" (
  set "SOCKET=wss://blinky.esquire.localhost:7443/socket"
  set "TOKEN_URL=http://esquire.localhost/kc-auth/realms/esquire/protocol/openid-connect/token"
) else if /i "%TARGET%"=="oke" (
  set "SOCKET=wss://blinky.esquire.mir0n.pro/socket"
  set "TOKEN_URL=https://esquire.mir0n.pro/kc-auth/realms/esquire/protocol/openid-connect/token"
) else (
  echo usage: blinky-money.bat docker^|k8s^|k8s-tls^|oke [account] [amount]
  exit /b 2
)

set "TRUSTSTORE=%LOCALAPPDATA%\esquire\postern-tls\truststore.p12"
set "JAVA_TLS="
if /i "%TARGET%"=="k8s-tls" set "JAVA_TLS=-Djavax.net.ssl.trustStore=%TRUSTSTORE%"
if /i "%TARGET%"=="k8s-tls" if not exist "%TRUSTSTORE%" (
  echo ERROR: no truststore -- run blinkyPostern\k8s-tls.bat first
  exit /b 2
)

set "LOCAL_K8S="
if /i "%TARGET%"=="k8s" set "LOCAL_K8S=1"
if /i "%TARGET%"=="k8s-tls" set "LOCAL_K8S=1"
if defined LOCAL_K8S (
  for /f "delims=" %%i in ('kubectl config current-context') do set "CTX=%%i"
)
if defined LOCAL_K8S if not "%CTX%"=="docker-desktop" (
  echo ERROR: kubectl context is "%CTX%", not "docker-desktop".
  echo Switch with: kubectl config use-context docker-desktop
  exit /b 2
)

set "JAR=%~dp0target\esquire-blinky.jar"
if not exist "%JAR%" (
  echo ERROR: no %JAR% -- build it: mvn -q -DskipTests -pl blinky -am package
  exit /b 2
)

set "ENVFILE=%~dp0..\..\explorer2\e2e-test\.env"
if not exist "%ENVFILE%" (
  echo ERROR: no %ENVFILE% -- it holds E2E_PASSWORD
  exit /b 2
)
set "BLINKY_PASSWORD="
for /f "usebackq tokens=1,* delims==" %%a in ("%ENVFILE%") do (
  if "%%a"=="E2E_PASSWORD" set "BLINKY_PASSWORD=%%b"
)
if "%BLINKY_PASSWORD%"=="" (
  echo ERROR: no E2E_PASSWORD in %ENVFILE%
  exit /b 2
)

rem The commands of one run go out together and may be served in any order, so the withdrawal runs
rem only after the deposit has its answer.
set "REF=blinky-%RANDOM%"
call :send deposit
if "%RC%"=="0" call :send withdrawal
echo [blinky] exit %RC%
exit /b %RC%

:send
echo [blinky] %TARGET%: %LOGIN% -- %1 of %AMOUNT% on account %ACCOUNT%, reference %REF%
echo %1 %KIND% %ACCOUNT% %AMOUNT% refCode2=%REF% | java %JAVA_TLS% -jar "%JAR%" --login %LOGIN% --socket %SOCKET% --token-url %TOKEN_URL%
set "RC=%ERRORLEVEL%"
exit /b 0

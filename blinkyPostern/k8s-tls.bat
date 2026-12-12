@echo off
rem The postern's TLS for the local k8s loadBalancer edge (set in values\blinky-postern.yaml):
rem   1. the files from postern-certs.bat: the server certificate, its truststore, the test client CA and the
rem      client certificates (see there)
rem   2. the Secret esquire-blinky-postern-tls (kubernetes.io/tls, with ca.crt) the chart mounts
rem Run again to renew: the Secret is replaced, and the postern takes the new files without a restart.
rem Either local k8s shape: the Secret is the same. Needs kubectl, keytool and openssl (see postern-certs.bat).
setlocal

for /f "delims=" %%i in ('kubectl config current-context') do set "CTX=%%i"
if not "%CTX%"=="docker-desktop" (
  echo ERROR: kubectl context is "%CTX%", not "docker-desktop".
  echo Switch with: kubectl config use-context docker-desktop
  exit /b 2
)

set "DIR=%LOCALAPPDATA%\esquire\postern-tls"
call "%~dp0postern-certs.bat"
if errorlevel 1 exit /b 1

kubectl create secret generic esquire-blinky-postern-tls --type=kubernetes.io/tls ^
  --from-file=tls.crt="%DIR%\tls.crt" --from-file=tls.key="%DIR%\tls.key" --from-file=ca.crt="%DIR%\ca.crt" ^
  --dry-run=client -o yaml | kubectl apply -f -
if errorlevel 1 exit /b 1

echo [postern-tls] Secret esquire-blinky-postern-tls applied; truststore: %DIR%\truststore.p12
exit /b 0

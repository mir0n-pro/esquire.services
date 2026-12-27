@echo off
setlocal

rem === ghcr-publish.bat -- the services2 images on ghcr.io/mir0n-pro, for a domain repository to build on ===
rem
rem Usage:
rem   ghcr-publish.bat              all: the eight native images and the three infra images
rem   ghcr-publish.bat <native>     one native image
rem                                 (gateway | biztree | enyman | keysmith | kcmaster | aukeep | mesnie | gateward)
rem   ghcr-publish.bat <infra>      one infra image (postgres | keycloak | activemq)
rem
rem Run by hand, once per services2 version, and again when that version changes. Needs GHCR_TOKEN, a GitHub
rem token with write:packages.
rem
rem The images:
rem   native  ghcr.io/mir0n-pro/esquire.<svc>-mock   the service with the mock; a domain adds its jar on top
rem   infra   ghcr.io/mir0n-pro/esquire-<infra>      used by a domain as it is
rem Each gets two tags, both from the top entry of doc\release_notes.txt (as k8s-rebuild reads it):
rem   v2.0.6                the version: a domain builds on it; a re-publish in the same version overwrites it
rem   v2.0.6-YYMM.DDHH      the entry's stamp: stays as the record of what was published
rem keycloak is pushed twice: the Dockerfile's own BASE (what k8s and OKE run), and the docker build with
rem BASE KC_DOCKER (26.6.0, as in compose.yaml), under the same tags with the suffix -docker (what docker
rem compose runs).
rem
rem Layout (the workspace):
rem   C:\MyProjects\esquire\
rem     db.seed2\           (build input of postgres)
rem     services2\          (this script; the native modules; postgres, keycloak, activemq)

set REGISTRY=ghcr.io/mir0n-pro
set PLATFORMS=linux/amd64,linux/arm64
set KC_DOCKER=quay.io/keycloak/keycloak:26.6.0
set S2=%~dp0
if "%S2:~-1%"=="\" set "S2=%S2:~0,-1%"
set ESQROOT=%S2%\..

set TARGET=%1
if "%TARGET%"=="" set TARGET=all

if "%GHCR_TOKEN%"=="" (
  echo ERROR: GHCR_TOKEN env var not set. Set it to a GitHub token with write:packages.
  exit /b 1
)

set "STAMP="
for /f "tokens=1" %%v in ('powershell -nop -c "(Select-String -Path '%S2%\doc\release_notes.txt' -Pattern '^v\d')[0].Line.Split(' ')[0]"') do set "STAMP=%%v"
if "%STAMP%"=="" ( echo ERROR: could not read the top entry of doc\release_notes.txt. & exit /b 1 )
for /f "tokens=1 delims=-" %%m in ("%STAMP%") do set "VERSION=%%m"

set "MODS="
if /i "%TARGET%"=="all"      set "MODS=gateway,bizTree,enyMan,keySmith,kcMaster,auKeep,mesnie,gateWard"
if /i "%TARGET%"=="gateway"  set "MODS=gateway"
if /i "%TARGET%"=="biztree"  set "MODS=bizTree"
if /i "%TARGET%"=="enyman"   set "MODS=enyMan"
if /i "%TARGET%"=="keysmith" set "MODS=keySmith"
if /i "%TARGET%"=="kcmaster" set "MODS=kcMaster"
if /i "%TARGET%"=="aukeep"   set "MODS=auKeep"
if /i "%TARGET%"=="mesnie"   set "MODS=mesnie"
if /i "%TARGET%"=="gateward" set "MODS=gateWard"
set "INFRA="
if /i "%TARGET%"=="postgres" set "INFRA=1"
if /i "%TARGET%"=="keycloak" set "INFRA=1"
if /i "%TARGET%"=="activemq" set "INFRA=1"
if not defined MODS if not defined INFRA (
  echo ERROR: unknown target "%TARGET%"
  echo Valid: all ^| gateway ^| biztree ^| enyman ^| keysmith ^| kcmaster ^| aukeep ^| mesnie ^| gateward ^| postgres ^| keycloak ^| activemq
  exit /b 1
)

echo === target=%TARGET% tags=%VERSION%,%STAMP% platforms=%PLATFORMS% ===

echo Logging in to ghcr.io...
echo %GHCR_TOKEN% | docker login ghcr.io -u mir0n-pro --password-stdin || goto :fail
docker buildx use desktop-linux 2>nul || docker buildx use default

rem xxx: clean, not just package -- an image takes target\*.jar as it finds it, and a stale jar would be published
if defined MODS (
  echo [mvn] building %MODS%...
  pushd "%S2%"
  call mvn -q clean package -DskipTests -pl %MODS% -am
  if errorlevel 1 ( popd & goto :fail )
  popd
)

if /i "%TARGET%"=="all" goto target_all
if defined INFRA (
  call :push_%TARGET% || goto :fail
  goto :done
)
call :native %TARGET% %MODS% || goto :fail
goto :done

:target_all
call :native gateway  gateway  || goto :fail
call :native biztree  bizTree  || goto :fail
call :native enyman   enyMan   || goto :fail
call :native keysmith keySmith || goto :fail
call :native kcmaster kcMaster || goto :fail
call :native aukeep   auKeep   || goto :fail
call :native mesnie   mesnie   || goto :fail
call :native gateward gateWard || goto :fail
call :push_postgres || goto :fail
call :push_keycloak || goto :fail
call :push_activemq || goto :fail
goto :done

:done
echo.
echo Done. %TARGET% pushed to %REGISTRY% as %VERSION% and %STAMP% for platforms: %PLATFORMS%
echo Verify: docker manifest inspect %REGISTRY%/esquire.gateway-mock:%VERSION%
exit /b 0

rem === Subroutines ===

:native
echo --- %REGISTRY%/esquire.%~1-mock (multi-arch)...
docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire.%~1-mock:%VERSION% -t %REGISTRY%/esquire.%~1-mock:%STAMP% --push -f "%S2%\%~2\Dockerfile" "%S2%\%~2" || exit /b 1
exit /b 0

:push_postgres
rem The context is the workspace root: the Dockerfile copies db.seed2 and services2\postgres\initdb.
echo --- %REGISTRY%/esquire-postgres (multi-arch)...
docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire-postgres:%VERSION% -t %REGISTRY%/esquire-postgres:%STAMP% --push -f "%S2%\postgres\Dockerfile" "%ESQROOT%" || exit /b 1
exit /b 0

:push_keycloak
echo --- %REGISTRY%/esquire-keycloak (multi-arch)...
docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire-keycloak:%VERSION% -t %REGISTRY%/esquire-keycloak:%STAMP% --push -f "%S2%\keycloak\Dockerfile.keycloak" "%S2%\keycloak" || exit /b 1
echo --- %REGISTRY%/esquire-keycloak, the docker build on %KC_DOCKER% (multi-arch)...
docker buildx build --platform %PLATFORMS% --build-arg BASE=%KC_DOCKER% -t %REGISTRY%/esquire-keycloak:%VERSION%-docker -t %REGISTRY%/esquire-keycloak:%STAMP%-docker --push -f "%S2%\keycloak\Dockerfile.keycloak" "%S2%\keycloak" || exit /b 1
exit /b 0

:push_activemq
echo --- %REGISTRY%/esquire-activemq (multi-arch)...
docker buildx build --platform %PLATFORMS% -t %REGISTRY%/esquire-activemq:%VERSION% -t %REGISTRY%/esquire-activemq:%STAMP% --push -f "%S2%\activemq\Dockerfile" "%S2%\activemq" || exit /b 1
exit /b 0

:fail
echo PUBLISH FAILED.
exit /b 1

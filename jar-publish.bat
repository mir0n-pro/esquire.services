@echo off
setlocal

rem === jar-publish.bat -- the services2 parent pom and esquire-common on GitHub Packages, for a domain to build on ===
rem
rem Usage:
rem   jar-publish.bat
rem
rem Run by hand, once per services2 version, and again when the code of common changes in the same version.
rem GitHub Packages takes a version ONCE, so a version that is already there is removed first (jar-remove.ps1).
rem Needs GHCR_TOKEN, a GitHub token with write:packages (the token ghcr-publish.bat uses), and delete:packages
rem when the version is already there.
rem
rem What it does, for the parent and common only (-pl common -am):
rem   1. checks that the token can remove what is published
rem   2. mvn clean verify: the build and the tests; when they fail, nothing is removed
rem   3. removes the version from GitHub Packages
rem   4. mvn deploy, without the tests; deployAtEnd: both or none
rem   esquire-parent   https://maven.pkg.github.com/mir0n-pro/esquire.services   (pom.xml distributionManagement)
rem   esquire-common
rem
rem Maven reads the token from a settings file written here to %TEMP%; the file holds only ${env.GHCR_TOKEN},
rem never the token itself.

set S2=%~dp0
if "%S2:~-1%"=="\" set "S2=%S2:~0,-1%"

if "%GHCR_TOKEN%"=="" (
  echo ERROR: GHCR_TOKEN env var not set. Set it to a GitHub token with write:packages.
  exit /b 1
)
if "%GITHUB_ACTOR%"=="" set GITHUB_ACTOR=mir0n-pro

set "SETTINGS=%TEMP%\esq-jar-publish-settings.xml"
> "%SETTINGS%" echo ^<settings^>^<servers^>
>>"%SETTINGS%" echo ^<server^>^<id^>github^</id^>^<username^>${env.GITHUB_ACTOR}^</username^>^<password^>${env.GHCR_TOKEN}^</password^>^</server^>
>>"%SETTINGS%" echo ^<server^>^<id^>armoury^</id^>^<username^>${env.GITHUB_ACTOR}^</username^>^<password^>${env.GHCR_TOKEN}^</password^>^</server^>
>>"%SETTINGS%" echo ^<server^>^<id^>herald^</id^>^<username^>${env.GITHUB_ACTOR}^</username^>^<password^>${env.GHCR_TOKEN}^</password^>^</server^>
>>"%SETTINGS%" echo ^</servers^>^</settings^>

echo === [jar-publish] esquire-parent and esquire-common to GitHub Packages ===
pushd "%S2%"
powershell -nop -ExecutionPolicy Bypass -File "%S2%\jar-remove.ps1" -Check || goto :stopped
call mvn -B -s "%SETTINGS%" clean verify -pl common -am || goto :stopped
powershell -nop -ExecutionPolicy Bypass -File "%S2%\jar-remove.ps1" || goto :failed
call mvn -B -s "%SETTINGS%" deploy -pl common -am -DskipTests -DdeployAtEnd=true || goto :failed
popd
echo Done. esquire-parent and esquire-common are on https://maven.pkg.github.com/mir0n-pro/esquire.services
exit /b 0

:stopped
popd
echo jar-publish stopped. Nothing was removed and nothing was published.
exit /b 1

:failed
popd
echo jar-publish FAILED after the build. The version may be missing on GitHub Packages: run jar-publish.bat again.
exit /b 1

@echo off
setlocal

rem === jar-publish.bat -- the services2 parent pom and esquire-common on GitHub Packages, for a domain to build on ===
rem
rem Usage:
rem   jar-publish.bat
rem
rem Run by hand, once per services2 version. GitHub Packages takes a version ONCE: a second publish of the same
rem version is refused. To publish it again, delete that version of both packages on GitHub first.
rem Needs GHCR_TOKEN, a GitHub token with write:packages (the token ghcr-publish.bat uses).
rem
rem What it does: mvn deploy -pl common -am, so the parent and common only. The tests run first, and with
rem deployAtEnd nothing is published unless the whole build passed.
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
call mvn -B -s "%SETTINGS%" deploy -pl common -am -DdeployAtEnd=true
set RC=%ERRORLEVEL%
popd
if not "%RC%"=="0" (
  echo jar-publish failed. If the version is already published, delete it on GitHub first.
  exit /b 1
)
echo Done. esquire-parent and esquire-common are on https://maven.pkg.github.com/mir0n-pro/esquire.services
exit /b 0

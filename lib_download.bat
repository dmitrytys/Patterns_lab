@echo off
setlocal EnableExtensions
cd /d "%~dp0"

set "VER=1.10.2"
set "JAR=junit-platform-console-standalone-%VER%.jar"
set "URL=https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/%VER%/%JAR%"
set "TARGET=libs\%JAR%"

echo === Download JUnit 5 console launcher ===

if not exist libs mkdir libs
if exist "%TARGET%" goto verify

echo %URL%
echo.

where curl.exe >nul 2>nul
if errorlevel 1 goto ps
echo [1/2] curl...
curl -L -f -o "%TARGET%" "%URL%"
if exist "%TARGET%" goto verify

:ps
where powershell.exe >nul 2>nul
if errorlevel 1 goto manual
echo [2/2] PowerShell...
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -OutFile '%TARGET%'"
if exist "%TARGET%" goto verify
goto manual

:verify
set "SIZE=0"
for %%F in ("%TARGET%") do set "SIZE=%%~zF"
if %SIZE% LSS 1000000 goto bad
echo.
echo [OK] %TARGET%   (%SIZE% bytes)
echo Next: test.bat
pause
exit /b 0

:bad
del "%TARGET%" >nul 2>nul
echo [ERROR] Downloaded file is broken / too small.

:manual
echo.
echo Download manually with a browser:
echo    %URL%
echo and save it to:
echo    %CD%\%TARGET%
pause
exit /b 1
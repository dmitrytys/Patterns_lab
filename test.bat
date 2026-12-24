@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo === BUILD + RUN TESTS (JUnit 5, no Maven) ===

where javac.exe >nul 2>nul
if errorlevel 1 goto nojdk

rem --- ищем jar в libs (любую версию) ---
set "JAR="
for %%F in (libs\junit-platform-console-standalone-*.jar) do set "JAR=%%~fF"
if defined JAR goto build

echo JUnit jar not found. Downloading...
call "%~dp0download-junit.bat"
for %%F in (libs\junit-platform-console-standalone-*.jar) do set "JAR=%%~fF"
if not defined JAR goto nojar

:build
echo JUnit: %JAR%
if not exist out mkdir out

rem --- список ВСЕХ .java (приложение + тесты), в кавычках и с '/' ---
> sources-all.txt (
  for /f "delims=" %%F in ('dir /s /b *.java') do (
    set "P=%%F"
    set "P=!P:\=/!"
    echo "!P!"
  )
)

echo.
echo [1/2] javac (app + tests)...
javac -encoding UTF-8 -cp "%JAR%" -d out @sources-all.txt
if errorlevel 1 goto buildfail

echo.
echo [2/2] running tests...
echo.
java -jar "%JAR%" --class-path out --scan-class-path --details=tree --disable-ansi-colors --fail-if-no-tests
set "RC=%ERRORLEVEL%"
echo.
if "%RC%"=="0" (echo [OK] ALL TESTS PASSED) else (echo [FAIL] exit code %RC%)
pause
exit /b %RC%

:nojdk
echo [ERROR] javac not found. Install JDK 17+ / set JAVA_HOME.
pause
exit /b 1

:nojar
echo [ERROR] JUnit jar is missing. Run download-junit.bat first.
pause
exit /b 1

:buildfail
echo.
echo [ERROR] Compilation failed. Fix the errors above.
pause
exit /b 1
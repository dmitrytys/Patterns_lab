@echo off
setlocal EnableExtensions
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ============================================
echo   BUILD + RUN   (javac / java, no Maven)
echo ============================================

where javac.exe >nul 2>nul
if errorlevel 1 goto nojdk

if not exist out mkdir out

echo [1/2] javac Main.java + all reachable sources (tests are NOT compiled)
javac -encoding UTF-8 -sourcepath . -d out Main.java
if errorlevel 1 goto buildfail

echo [2/2] java Main
echo.
java -cp out Main
echo.
pause
exit /b 0

:nojdk
echo [ERROR] javac not found. Install JDK 17+ and add it to PATH,
echo         or set JAVA_HOME to your JDK folder.
pause
exit /b 1

:buildfail
echo.
echo [ERROR] Compilation failed. Fix the errors above and run again.
pause
exit /b 1
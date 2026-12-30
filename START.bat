@echo off
cd /d "%~dp0tomcat\bin"
set "CATALINA_HOME="
set "CATALINA_BASE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" goto run
set "JAVA_HOME="
set "JRE_HOME="
for /f "tokens=1,* delims==" %%a in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /c:"java.home ="') do set "JRE_HOME=%%b"
if defined JRE_HOME set "JRE_HOME=%JRE_HOME:~1%"
if defined JRE_HOME goto run
for %%r in ("%ProgramFiles%\Eclipse Adoptium" "%ProgramFiles%\Java" "%ProgramFiles%\Microsoft") do for /d %%d in ("%%~r\*") do if exist "%%d\bin\java.exe" set "JRE_HOME=%%d"
if defined JRE_HOME goto run
echo Java was not found. Install Java 17 or newer from https://adoptium.net then run START.bat again.
pause
exit /b 1
:run
echo Open http://localhost:8080/you-matter/  (keep this window open)
start "" /b cmd /c "timeout /t 8 >nul & start http://localhost:8080/you-matter/"
call catalina.bat run
pause

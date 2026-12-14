@echo off
cd /d "%~dp0.."
set "JAVA="
rem Cari JDK di lokasi pemasangan yang umum
for %%P in ("%ProgramFiles%\Java" "%ProgramFiles%\Eclipse Adoptium" "%ProgramFiles%\Microsoft" "%ProgramFiles%\Zulu" "%ProgramFiles%\Amazon Corretto" "%ProgramFiles%\BellSoft" "%USERPROFILE%\.jdks" "%ProgramFiles%") do (
    for /d %%D in ("%%~P\*") do (
        if exist "%%~D\bin\javac.exe" set "JAVA=%%~D\bin\java.exe"
        if exist "%%~D\jdk\bin\javac.exe" set "JAVA=%%~D\jdk\bin\java.exe"
    )
)
if not defined JAVA set "JAVA=java"
"%JAVA%" -jar "%~dp0sikursus-desktop-app.jar"
if errorlevel 1 pause

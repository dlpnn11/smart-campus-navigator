@echo off
setlocal enabledelayedexpansion

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac tidak ditemukan. Pastikan JDK 17+ sudah terpasang dan ada di PATH.
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] java tidak ditemukan. Pastikan JDK 17+ sudah terpasang dan ada di PATH.
    exit /b 1
)

if not exist out mkdir out
del /q sources.txt 2>nul
for /r "src\main\java" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> sources.txt
)

javac --release 17 -encoding UTF-8 -d out @sources.txt
set "COMPILE_ERR=%errorlevel%"
del /q sources.txt 2>nul

if not "%COMPILE_ERR%"=="0" (
    echo [ERROR] Kompilasi Java gagal.
    exit /b %COMPILE_ERR%
)

java -cp out com.campusnav.Main
endlocal

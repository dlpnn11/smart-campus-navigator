@echo off
setlocal enabledelayedexpansion

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac tidak ditemukan. Pastikan JDK 17+ sudah terpasang.
    exit /b 1
)

if not exist out-test mkdir out-test
del /q sources-test.txt 2>nul
for /r "src\main\java" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> sources-test.txt
)
for /r "src\test\java" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> sources-test.txt
)

javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out-test @sources-test.txt
set "COMPILE_ERR=%errorlevel%"
del /q sources-test.txt 2>nul

if not "%COMPILE_ERR%"=="0" (
    echo [ERROR] Kompilasi test Java gagal.
    exit /b %COMPILE_ERR%
)

echo === Menjalankan Pengujian Java ===
java -cp out-test com.campusnav.NavigatorTestRunner
if errorlevel 1 exit /b 1

echo.
echo === Menjalankan Pengujian SWI-Prolog ===
set "SWIPL_CMD=swipl"
where swipl >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\swipl\bin\swipl.exe" (
        set "SWIPL_CMD=C:\Program Files\swipl\bin\swipl.exe"
    ) else (
        echo [INFO] swipl tidak ditemukan di PATH. Lewati uji Prolog otomatis; silakan install SWI-Prolog untuk menjalankan prolog/test_queries.pl.
        exit /b 0
    )
)

"%SWIPL_CMD%" -q -s prolog/test_queries.pl -g run_tests -t halt
if errorlevel 1 exit /b 1

echo.
echo [SUCCESS] Semua pengujian Java dan SWI-Prolog lulus.
endlocal

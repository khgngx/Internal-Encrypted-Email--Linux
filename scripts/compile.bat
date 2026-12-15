@echo off
setlocal
set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%.."
echo === Compiling Secure Mail Client ===

if not exist "target\classes" mkdir "target\classes"

REM Copy resources
xcopy /E /I /Y "src\main\resources" "target\classes" >nul 2>&1

REM Collect all Java sources to avoid circular package compilation order issues
set SOURCES_FILE=%TEMP%\securemail_sources_%RANDOM%.txt
dir /s /b "src\main\java\*.java" > "%SOURCES_FILE%"

echo Compiling Java sources...
javac -encoding UTF-8 -cp "lib\*" -d target\classes @"%SOURCES_FILE%"
set COMPILE_RC=%ERRORLEVEL%
del /q "%SOURCES_FILE%" >nul 2>&1

if %COMPILE_RC% NEQ 0 (
    echo === Compilation FAILED with exit code %COMPILE_RC% ===
    exit /b %COMPILE_RC%
)

echo === Compilation Complete ===
endlocal

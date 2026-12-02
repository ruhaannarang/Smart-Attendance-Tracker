@echo off
setlocal
cd /d "%~dp0"

echo Compiling Smart Attendance Tracker...
if not exist out mkdir out
javac -encoding UTF-8 -d out ^
    src\com\smartattendance\*.java ^
    src\com\smartattendance\model\*.java ^
    src\com\smartattendance\service\*.java ^
    src\com\smartattendance\storage\*.java ^
    src\com\smartattendance\ui\*.java

if %ERRORLEVEL% neq 0 (
    echo Compilation failed. Please make sure JDK ^(javac and java^) is installed and on PATH.
    pause
    exit /b %ERRORLEVEL%
)

echo Launching Smart Attendance Tracker...
start "" javaw -cp out com.smartattendance.Main
exit /b 0

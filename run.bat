@echo off
REM Library Management System - Compile and Run Script
REM Compiles with Java 8 compatibility and runs the GUI application

echo ========================================
echo Library Management System - OOP Demo
echo ========================================
echo.

echo [1/3] Cleaning old class files...
del *.class 2>nul
echo Done.
echo.

echo [2/3] Compiling Java sources (Java 8 compatible)...
javac -source 1.8 -target 1.8 *.java
if errorlevel 1 (
    echo.
    echo ========================================
    echo COMPILATION FAILED!
    echo ========================================
    pause
    exit /b 1
)
echo Compilation successful.
echo.

echo [3/3] Starting Library GUI...
echo.
java LibraryGUI

echo.
echo Application closed.
pause
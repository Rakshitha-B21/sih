@echo off
title Exam Stress Analyzer - GUI Version
echo.
echo ═══════════════════════════════════════════════════════════════
echo    EXAM STRESS ANALYZER - GRAPHICAL UI VERSION
echo ═══════════════════════════════════════════════════════════════
echo.
echo Checking for JavaFX...
echo.

REM Try to find JavaFX
set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk-21\lib
if not exist "%JAVAFX_PATH%" (
    set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk-20\lib
)
if not exist "%JAVAFX_PATH%" (
    set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk-19\lib
)
if not exist "%JAVAFX_PATH%" (
    set JAVAFX_PATH=C:\Program Files\Java\javafx-sdk\lib
)

if exist "%JAVAFX_PATH%" (
    echo JavaFX found at: %JAVAFX_PATH%
    echo Starting GUI application...
    echo.
    java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml StressAnalyzerGUI
) else (
    echo.
    echo ERROR: JavaFX not found!
    echo.
    echo Please install JavaFX SDK from: https://openjfx.io/
    echo.
    echo Or download from: https://gluonhq.com/products/javafx/
    echo.
    echo Installation instructions:
    echo 1. Download JavaFX SDK for Windows
    echo 2. Extract to C:\Program Files\Java\javafx-sdk-XX\
    echo 3. Run this script again
    echo.
    echo Alternatively, run the console version using: run_console.bat
    echo.
)

pause

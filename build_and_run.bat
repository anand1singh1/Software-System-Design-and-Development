@echo off
title Library Management System - Build and Run
echo ============================================
echo   Library Management System - Build Script
echo ============================================
echo.

set JAVAC="C:\Users\Acer\.antigravity-ide\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\javac.exe"
set JAVA="C:\Users\Acer\.antigravity-ide\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe"

echo Compiling...
if not exist out mkdir out
%JAVAC% -d out -sourcepath src src\com\library\gui\MainFrame.java
if %ERRORLEVEL% NEQ 0 (
    echo COMPILATION FAILED!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Launching application...
%JAVA% -cp out com.library.gui.MainFrame
pause

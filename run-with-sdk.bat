@echo off
rem Alternative without Maven: set JAVAFX_HOME to an extracted JavaFX SDK (https://gluonhq.com/products/javafx/)
rem   set JAVAFX_HOME=C:\javafx-sdk-21
cd /d "%~dp0"
if "%JAVAFX_HOME%"=="" (echo Set JAVAFX_HOME to your JavaFX SDK folder & exit /b 1)
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > out\sources.txt
javac -encoding UTF-8 --release 17 --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -d out @out\sources.txt
if errorlevel 1 exit /b 1
xcopy /s /y /q src\main\resources\* out\ >nul
java --module-path "%JAVAFX_HOME%\lib" --add-modules javafx.controls -cp out Main

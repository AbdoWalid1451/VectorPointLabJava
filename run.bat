@echo off
rem Starts the application with Maven (downloads JavaFX the first time). Needs JDK 17+ and Maven.
cd /d "%~dp0"
mvn -q javafx:run

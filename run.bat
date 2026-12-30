@echo off
cd /d "%~dp0"
java -jar Guess.jar
if errorlevel 1 pause


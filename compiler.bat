@echo off
REM Compile SnowRide (sans les tests) dans le dossier bin\
if not exist bin mkdir bin
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
del sources.txt
echo Compilation terminee : lancez lancer.bat

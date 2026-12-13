#!/bin/sh
# Compile SnowRide (sans les tests) dans le dossier bin/
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java") && echo "Compilation terminée : lancez ./lancer.sh"

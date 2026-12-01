#!/usr/bin/env bash
set -e

cd "$(dirname "$0")/.."

if command -v mvn >/dev/null 2>&1; then
    echo "Compilando com Maven..."
    mvn -q clean package
    exec java -jar target/turismo-viagens.jar "${1:-dados}"
fi

echo "Maven nao encontrado. Compilando apenas com javac..."
mkdir -p out
find src/main/java -name "*.java" > /tmp/turismo-fontes.txt
javac -encoding UTF-8 -d out @/tmp/turismo-fontes.txt
exec java -cp out br.com.turismo.console.App "${1:-dados}"

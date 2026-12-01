#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

PLANTUML_JAR="${PLANTUML_JAR:-plantuml.jar}"
DOT_BIN="${DOT_BIN:-$(command -v dot || true)}"

if [ ! -f "$PLANTUML_JAR" ]; then
    echo "PlantUML nao encontrado em $PLANTUML_JAR"
    echo "Baixe com: curl -sSL -o plantuml.jar https://repo1.maven.org/maven2/net/sourceforge/plantuml/plantuml/1.2024.7/plantuml-1.2024.7.jar"
    exit 1
fi

if [ -n "$DOT_BIN" ]; then
    export PATH="$(dirname "$DOT_BIN"):$PATH"
fi

echo "Gerando diagramas..."
java -jar "$PLANTUML_JAR" -tpng -Playout=elk diagrama_dominio.puml
java -jar "$PLANTUML_JAR" -tpng -Playout=elk diagrama_classes.puml

echo "Concluido:"
ls -la *.png

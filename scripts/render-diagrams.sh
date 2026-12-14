#!/usr/bin/env bash
# Renders the Report 4 diagrams (docs/diagrams/src/*.puml) to PNG in docs/diagrams/png.
#
#   python3 scripts/report4_diagrams.py              # write the .puml sources first
#   PLANTUML_JAR=/path/to/plantuml.jar scripts/render-diagrams.sh
#
# Uses, in order: $PLANTUML_JAR with Java, a `plantuml` command on the PATH, or the plantuml/plantuml
# Docker image. Without Graphviz (`dot`) it uses PlantUML's built-in layout engine (Smetana).
# A diagram that has a draw.io source (src/<id>.drawio) is rendered from that instead, with the
# rlespinasse/drawio-desktop-headless Docker image; its .puml is skipped.
set -euo pipefail
cd "$(dirname "$0")/.."

SRC=docs/diagrams/src
OUT=docs/diagrams/png
mkdir -p "$OUT"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

# Copy the sources; without Graphviz, ask each diagram for the built-in layout.
for f in "$SRC"/*.puml; do
    [ -f "${f%.puml}.drawio" ] && continue
    if command -v dot >/dev/null 2>&1; then
        cp "$f" "$WORK/"
    else
        sed '0,/^@startuml/s//@startuml\n!pragma layout smetana/' "$f" > "$WORK/$(basename "$f")"
    fi
done

JAVA=${JAVA_HOME:+$JAVA_HOME/bin/}java
if [ -n "${PLANTUML_JAR:-}" ]; then
    "$JAVA" -Djava.awt.headless=true -DPLANTUML_LIMIT_SIZE=16384 -jar "$PLANTUML_JAR" -tpng -o "$PWD/$OUT" "$WORK"/*.puml
elif command -v plantuml >/dev/null 2>&1; then
    PLANTUML_LIMIT_SIZE=16384 plantuml -tpng -o "$PWD/$OUT" "$WORK"/*.puml
elif command -v docker >/dev/null 2>&1; then
    docker run --rm -u "$(id -u):$(id -g)" -e PLANTUML_LIMIT_SIZE=16384 \
        -v "$WORK":/src -v "$PWD/$OUT":/out plantuml/plantuml -tpng -o /out /src/*.puml
else
    echo "No PlantUML found: set PLANTUML_JAR, install plantuml, or start Docker." >&2
    exit 1
fi
for f in "$SRC"/*.drawio; do
    [ -f "$f" ] || continue
    id=$(basename "$f" .drawio)
    cp "$f" "$WORK/$id.drawio"
    docker run --rm --shm-size=1g -v "$WORK":/data -w /data rlespinasse/drawio-desktop-headless \
        -x -f png -s 2 -b 10 -o "$id.png" "$id.drawio"
    cp "$WORK/$id.png" "$OUT/$id.png"
done
echo "Rendered $(ls "$OUT"/*.png | wc -l) diagrams into $OUT"

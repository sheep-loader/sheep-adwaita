#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
MOD_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$MOD_DIR"
if [ -x "./mvnw" ]; then
  ./mvnw package
else
  mvn package
fi

JAR_NAME="sheep-adwaita-1.0.0.jar"
SRC="$MOD_DIR/target/$JAR_NAME"
DIST="$MOD_DIR/dist"
mkdir -p "$DIST"
cp "$SRC" "$DIST/$JAR_NAME"
( cd "$DIST" && sha256sum "$JAR_NAME" > "$JAR_NAME.sha256" )

if unzip -l "$DIST/$JAR_NAME" | grep 'mod.json' >/dev/null; then
  echo "PC JAR OK: $DIST/$JAR_NAME"
else
  echo "PC JAR verification failed: mod.json missing" >&2
  exit 1
fi

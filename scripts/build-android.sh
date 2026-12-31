#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
MOD_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

if [ "${1:-}" != "" ]; then
  PATCHER="$1"
elif [ "${SHEEP_MOBILE_PATCHER:-}" != "" ]; then
  PATCHER="$SHEEP_MOBILE_PATCHER"
else
  PATCHER=""
  for candidate in \
    "$MOD_DIR/../sheep-loader-android/release/sheep-loader-0.9.7/sheep-mobile-patcher.jar" \
    "$MOD_DIR/../sheep-loader-android/sheep-mobile-patcher/target/sheep-mobile-patcher.jar" \
    "$MOD_DIR/sheep-mobile-patcher.jar"; do
    if [ -f "$candidate" ]; then
      PATCHER="$candidate"
      break
    fi
  done
fi

if [ -z "$PATCHER" ] || [ ! -f "$PATCHER" ]; then
  echo "sheep-mobile-patcher.jar not found. Pass its path as the first argument or set SHEEP_MOBILE_PATCHER." >&2
  exit 1
fi

PC_JAR="$MOD_DIR/target/sheep-adwaita-1.0.0.jar"
if [ ! -f "$PC_JAR" ]; then
  bash "$SCRIPT_DIR/build-pc.sh"
fi

OUT="$MOD_DIR/target/sheep-adwaita-1.0.0-android.jar"
java -Djava.awt.headless=true -Xmx1g -jar "$PATCHER" pack-mod "$PC_JAR" -o "$OUT"

DIST="$MOD_DIR/dist"
mkdir -p "$DIST"
cp "$OUT" "$DIST/"
( cd "$DIST" && sha256sum "sheep-adwaita-1.0.0-android.jar" > "sheep-adwaita-1.0.0-android.jar.sha256" )
cp "$PC_JAR" "$DIST/"
( cd "$DIST" && sha256sum "sheep-adwaita-1.0.0.jar" > "sheep-adwaita-1.0.0.jar.sha256" )

if ! unzip -l "$OUT" | grep 'classes.dex' >/dev/null; then
  echo "Android DEX JAR verification failed: classes.dex missing" >&2
  exit 1
fi
if unzip -l "$OUT" | grep '\.class' >/dev/null; then
  echo "Android DEX JAR verification failed: .class entries present" >&2
  exit 1
fi
echo "Android DEX JAR OK: $DIST/sheep-adwaita-1.0.0-android.jar"

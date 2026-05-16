#!/usr/bin/env bash
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
MAVEN_VERSION="3.9.9"
MAVEN_DIR="$DIR/.mvn/apache-maven-$MAVEN_VERSION"
MAVEN_BIN="$MAVEN_DIR/bin/mvn"
if [ ! -x "$MAVEN_BIN" ]; then
  echo "Maven n'est pas installe. Telechargement automatique de Maven $MAVEN_VERSION..."
  ZIP="/tmp/apache-maven-$MAVEN_VERSION-bin.zip"
  URL="https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -L "$URL" -o "$ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget "$URL" -O "$ZIP"
  else
    echo "Erreur: curl ou wget est necessaire pour telecharger Maven." >&2
    exit 1
  fi
  unzip -q "$ZIP" -d "$DIR/.mvn"
fi
exec "$MAVEN_BIN" "$@"

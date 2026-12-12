#!/bin/sh
# Maven Wrapper mínimo: descarga Maven (ver .mvn/wrapper/maven-wrapper.properties) y lo ejecuta.
set -e
BASE_DIR=$(cd "$(dirname "$0")" && pwd)
PROPS="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"
URL=$(sed -n 's/^distributionUrl=//p' "$PROPS" | tr -d '\r')
NAME=$(basename "$URL" -bin.tar.gz)
DIST_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$NAME"
MVN="$DIST_DIR/$NAME/bin/mvn"

if [ ! -x "$MVN" ]; then
  echo "Descargando $NAME ..." >&2
  mkdir -p "$DIST_DIR"
  TMP="$DIST_DIR/$NAME-bin.tar.gz"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$URL" -o "$TMP"
  else
    wget -q "$URL" -O "$TMP"
  fi
  tar -xzf "$TMP" -C "$DIST_DIR"
  rm -f "$TMP"
fi

exec "$MVN" "$@"

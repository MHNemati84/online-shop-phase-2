#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
BUILD_DIR="target/release-classes"
mkdir -p "$BUILD_DIR" dist
find src/main/java -name '*.java' | sort > target/release-sources.txt
javac -encoding UTF-8 -parameters --release 21 -d "$BUILD_DIR" @target/release-sources.txt
jar --create --file dist/online-shop-1.0.0.jar \
    --main-class ir.ac.aut.shop.OnlineShopApplication -C "$BUILD_DIR" .
echo "JAR built: $ROOT/dist/online-shop-1.0.0.jar"

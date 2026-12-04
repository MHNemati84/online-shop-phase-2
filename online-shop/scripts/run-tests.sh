#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
BUILD_DIR="target/acceptance-test-classes"
mkdir -p "$BUILD_DIR"
find src/main/java src/test/java -name '*.java' | sort > "$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -parameters --release 21 -d "$BUILD_DIR" @"$BUILD_DIR/sources.txt"
java -Dfile.encoding=UTF-8 -cp "$BUILD_DIR" ir.ac.aut.shop.ShopAcceptanceTests

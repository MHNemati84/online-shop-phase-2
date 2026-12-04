#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
BUILD_DIR="target/model-check-classes"
GENERATED="target/model-class-tables-generated.tex"
mkdir -p "$BUILD_DIR"
find src/main/java -name '*.java' | sort > "$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -parameters --release 21 -d "$BUILD_DIR" @"$BUILD_DIR/sources.txt"
javac -encoding UTF-8 --release 21 -d "$BUILD_DIR" tools/ClassDocDumper.java
java -cp "$BUILD_DIR" ClassDocDumper "$BUILD_DIR" "$GENERATED"
EXPECTED="target/model-class-tables-expected.tex"
NORMALIZED="target/model-class-tables-normalized.tex"
tr -d '\r' < "$ROOT/../docs/class-inventory.tex" > "$EXPECTED"
tr -d '\r' < "$GENERATED" > "$NORMALIZED"
if diff -q "$EXPECTED" "$NORMALIZED" > /dev/null; then
    echo "MODEL/CODE SYNC: PASS (all reflected fields and method signatures match)"
else
    echo "MODEL/CODE SYNC: FAIL (rerun documentation generation after code changes)"
    diff -u "$EXPECTED" "$NORMALIZED" | sed -n '1,80p' || true
    exit 1
fi

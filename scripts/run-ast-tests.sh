#!/usr/bin/env bash
# Run after build-parser.sh. Compare the entire tree or diagnostic, including indentation.
set -euo pipefail
cd "$(dirname "$0")/.."
actual=$(mktemp)
trap 'rm -f "$actual"' EXIT
for source in examples/ast/{valid,invalid}/*.js; do
    expected=0
    if [[ $source == */invalid/* ]]; then expected=1; fi
    status=0
    java -cp "build/classes:${ANTLR_JAR:-lib/*}" com.compiler.parser.Main "$source" >"$actual" 2>&1 || status=$?
    diff -u "${source%.js}.txt" "$actual"
    if (( status != expected )); then
        echo "$source returned $status, expected $expected" >&2
        exit 1
    fi
    echo "PASS $source"
done

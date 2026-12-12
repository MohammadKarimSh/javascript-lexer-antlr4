#!/usr/bin/env bash
# Regenerates Lexer tokens + Parser from the .g4 files and compiles everything.
# Usage:  ANTLR_JAR=lib/antlr-4.13.2-complete.jar scripts/build-parser.sh
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

ANTLR_JAR="${ANTLR_JAR:-$(ls lib/antlr4*-complete.jar lib/antlr-*-complete.jar 2>/dev/null | head -1 || true)}"
if [[ -z "${ANTLR_JAR}" ]]; then
  echo "ANTLR jar not found. Set ANTLR_JAR=/path/to/antlr-4.x-complete.jar" >&2
  exit 1
fi
ANTLR_JAR="$(realpath "$ANTLR_JAR")"
antlr() { java -jar "$ANTLR_JAR" "$@"; }

GRAMMARS=src/main/antlr4
LEXER_PKG=com.compiler.lexer.generated
PARSER_PKG=com.compiler.parser.generated
GEN_LEXER=build/generated/lexer
GEN_PARSER=build/generated/parser
CLASSES=build/classes

rm -rf build
mkdir -p "$GEN_LEXER/${LEXER_PKG//.//}" "$GEN_PARSER/${PARSER_PKG//.//}" "$CLASSES"

# ANTLR keeps the grammar's relative path under -o, so run it from inside the
# grammar folder with bare file names: that puts JavaScriptLexer.tokens exactly
# where -lib points (otherwise: "implicit definition of token ..." warnings).
LEXER_OUT="$ROOT/$GEN_LEXER/${LEXER_PKG//.//}"
PARSER_OUT="$ROOT/$GEN_PARSER/${PARSER_PKG//.//}"

echo "==> [1/3] Lexer (fresh .tokens)"
( cd "$GRAMMARS" && antlr -Dlanguage=Java -package "$LEXER_PKG" \
      -o "$LEXER_OUT" JavaScriptLexer.g4 )

echo "==> [2/3] Parser (tokenVocab from the fresh .tokens)"
( cd "$GRAMMARS" && antlr -Dlanguage=Java -package "$PARSER_PKG" -visitor -listener \
      -lib "$LEXER_OUT" -o "$PARSER_OUT" JavaScriptParser.g4 )

echo "==> [3/3] javac"
SOURCES=$(find src/main/java "$GEN_PARSER" -name '*.java')
# If the project already keeps its own generated lexer in src/, don't compile a second copy.
if ! find src/main/java -name 'JavaScriptLexer.java' | grep -q .; then
  SOURCES="$SOURCES $(find "$GEN_LEXER" -name '*.java')"
fi
# shellcheck disable=SC2086
javac -encoding UTF-8 -cp "$ANTLR_JAR" -d "$CLASSES" $SOURCES

echo "OK -> $CLASSES"

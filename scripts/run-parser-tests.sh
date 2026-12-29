#!/usr/bin/env bash
# Parser integration tests. Build first:  ANTLR_JAR=lib/antlr-4.13.2-complete.jar scripts/build-parser.sh
# Run:   ANTLR_JAR=lib/antlr-4.13.2-complete.jar scripts/run-parser-tests.sh
#
# examples/parser/valid/*.js             must parse            (exit 0, "OK: parsed without errors")
# examples/parser/invalid/syntax/*.js    must fail in parser   (exit 1, "--- Syntax Errors")
# examples/parser/invalid/lexical/*.js   must stop at lexer    (exit 1, "--- Lexical Errors", parser skipped)
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR="${ANTLR_JAR:-$(ls lib/antlr*-complete.jar 2>/dev/null | head -1)}"
[[ -n "$JAR" ]] || { echo "set ANTLR_JAR=/path/to/antlr-complete.jar" >&2; exit 2; }
JAR="$(realpath "$JAR")"
[[ -d build/classes ]] || { echo "build/classes missing: run scripts/build-parser.sh first" >&2; exit 2; }

# run <args...>  -> sets OUT (stdout+stderr, JVM noise removed) and CODE (exit code)
run() {
  OUT=$(java -cp "build/classes:$JAR" com.compiler.parser.Main "$@" 2>&1 | grep -v -e JAVA_TOOL_OPTIONS -e _JAVA_OPTIONS; exit "${PIPESTATUS[0]}")
  CODE=$?
}

pass=0; fail=0
ok()  { pass=$((pass+1)); printf '  PASS  %s\n' "$1"; }
bad() { fail=$((fail+1)); printf '  FAIL  %s\n' "$1"; [[ -n "${2:-}" ]] && printf '%s\n' "$2" | head -6 | sed 's/^/        /'; }

echo "== valid: must parse"
for f in examples/parser/valid/*.js; do
  run "$f" --quiet
  if [[ $CODE -eq 0 && "$OUT" == *"OK: parsed without errors"* ]]; then ok "$f"; else bad "$f (exit $CODE)" "$OUT"; fi
done

echo "== invalid/syntax: must fail in the parser"
for f in examples/parser/invalid/syntax/*.js; do
  run "$f" --quiet
  if [[ $CODE -eq 1 && "$OUT" == *"--- Syntax Errors"* && "$OUT" != *"Lexical Errors"* ]]; then ok "$f"; else bad "$f (exit $CODE)" "$OUT"; fi
done

echo "== invalid/lexical: must stop before the parser"
for f in examples/parser/invalid/lexical/*.js; do
  run "$f" --quiet
  if [[ $CODE -eq 1 && "$OUT" == *"--- Lexical Errors"* && "$OUT" == *"parsing skipped"* && "$OUT" != *"Syntax Errors"* ]]; then ok "$f"; else bad "$f (exit $CODE)" "$OUT"; fi
done

# expect_out <name> <file> <fixed text that must appear in the output>
expect_out() {
  run "$2" --quiet
  if [[ "$OUT" == *"$3"* ]]; then ok "$1"; else bad "$1" "expected: $3"$'\n'"$OUT"; fi
}

echo "== error positions (line:column, same format as the lexer)"
expect_out "error at 1:5 for 'a + ;'"        examples/parser/invalid/syntax/02-missing-operand.js "Error at 1:5 "
expect_out "error at 2:5 for the 2nd line"   examples/parser/invalid/syntax/04-error-on-line-2.js   "Error at 2:5 "
expect_out "lexical error at 1:5 for '3x'"   examples/parser/invalid/lexical/01-invalid-number.js   "Error at 1:5 "

run - --negative-tests=2 <<'CASES'
const x = 1;
// if () {}
let a = ;
x = 1;
CASES
if [[ $CODE -eq 1 && "$OUT" == *"3 cases, 2 syntax errors, 1 failed"* && $(grep -c '^Line ' <<<"$OUT") -eq 3 ]]; then
  ok "one result per negative test, including unexpected acceptance"
else
  bad "negative test summary" "$OUT"
fi

run - --negative-tests=1 --error-trees <<<'let badBin = 1 + * 2;'
if [[ $CODE -eq 0 && "$OUT" == *"program"* && "$OUT" == *"<error: '*'>"* ]]; then
  ok "negative test tree marks unexpected token"
else
  bad "negative test tree" "$OUT"
fi

echo "== tree structure"
# tree <name> <source> <regex that must match the LISP tree>
tree() {
  run - --lisp <<<"$2"
  if grep -Eq -- "$3" <<<"$OUT"; then ok "$1"; else bad "$1" "$OUT"; fi
}
tree "a - b + c is left-associative: (a - b) + c" 'a - b + c;' '\(expression \(expression \(expression \(primary \(identifier a\)\)\) - \(expression \(primary \(identifier b\)\)\)\) [+] \(expression \(primary \(identifier c\)\)\)\)'
tree "a + 1; is one expressionStatement" 'a + 1;' '\(expressionStatement \(expressionSequence \(expression .* [+] .*\) \(eos ;\)\)'
tree "two statements give two statement nodes"    'a; b;'      '\(statement .*\) \(statement '
tree "empty program parses"                       ''           '\(program <EOF>\)'

echo "== exit codes"
run examples/parser/does-not-exist.js
[[ $CODE -eq 2 ]] && ok "missing file -> exit 2" || bad "missing file -> exit 2 (got $CODE)" "$OUT"

echo
echo "passed: $pass   failed: $fail"
[[ $fail -eq 0 ]]

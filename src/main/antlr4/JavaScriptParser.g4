parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

@header {
import com.compiler.parser.engine.JavaScriptParserBase;
}

// ===================== Member 5: entry point =====================
program
    : statementList? EOF
    ;

statementList
    : statement+
    ;

// =====================================================================
// TEMPORARY PLACEHOLDERS (so the pipeline builds before members 1-4 push).
// DELETE this whole block when their rules arrive. They own these rules:
//   statement                         -> list of all statement kinds (members 2, 3, 4)
//   expressionStatement, singleExpression, primaryExpression -> member 1
// =====================================================================
statement
    : expressionStatement
    ;

expressionStatement
    : singleExpression SEMICOLON
    ;

singleExpression
    : singleExpression (PLUS | MINUS) singleExpression    # AdditiveExpression
    | IDENTIFIER                                          # IdentifierExpression
    | INTEGER                                             # IntegerExpression
    ;

// ===== Member 1: Expressions       (singleExpression, literals, ...) =====
// ===== Member 2: Declarations/ASI  (variableStatement, eos, return, ...) =====
// ===== Member 3: Control flow      (if, for, switch, try, labels) =====
// ===== Member 4: Functions/Classes (function, arrow, class, import/export) =====

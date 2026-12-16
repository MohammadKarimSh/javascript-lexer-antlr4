parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

import FunctionRules, JavaScriptControlFlow, JavaScriptStatements, ExpressionRules;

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

// Member 5: dispatch to the team grammars.
statement
    : block
    | ifStatement
    | switchStatement
    | forStatement
    | forInStatement
    | forOfStatement
    | whileStatement
    | doWhileStatement
    | tryStatement
    | labelledStatement
    | functionDeclaration
    | asyncFunctionDeclaration
    | member2Statement
    ;

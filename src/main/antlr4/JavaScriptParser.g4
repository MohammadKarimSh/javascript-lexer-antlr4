parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

import JavaScriptClasses, JavaScriptModules, FunctionRules, JavaScriptControlFlow, JavaScriptStatements, ExpressionRules;

@header {
import com.compiler.parser.engine.JavaScriptParserBase;
}

// ===================== Member 5: entry point =====================
programS
    : (importDeclaration | exportDeclaration | statement)* EOF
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
    | classDeclaration
    | functionDeclaration
    | asyncFunctionDeclaration
    | member2Statement
    ;

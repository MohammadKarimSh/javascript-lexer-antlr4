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
program
    : (importDeclaration | exportDeclaration | statement)* EOF # BuildProgram
    ;

statementList
    : statement+ # BuildStatementList
    ;

// Member 5: dispatch to the team grammars.
statement
    : block # StatementFromBlock
    | ifStatement # StatementFromIfStatement
    | switchStatement # StatementFromSwitchStatement
    | forStatement # StatementFromForStatement
    | forInStatement # StatementFromForInStatement
    | forOfStatement # StatementFromForOfStatement
    | whileStatement # StatementFromWhileStatement
    | doWhileStatement # StatementFromDoWhileStatement
    | tryStatement # StatementFromTryStatement
    | labelledStatement # StatementFromLabelledStatement
    | classDeclaration # StatementFromClassDeclaration
    | functionDeclaration # StatementFromFunctionDeclaration
    | asyncFunctionDeclaration # StatementFromAsyncFunctionDeclaration
    | member2Statement # StatementFromMember2Statement
    ;

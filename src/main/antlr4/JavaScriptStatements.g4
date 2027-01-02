parser grammar JavaScriptStatements;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

@header {
import com.compiler.parser.engine.JavaScriptParserBase;
}

import ExpressionRules;


statementsEntry
    : member2Statement* EOF # BuildStatementsEntry
    ;

member2Statement
    : variableStatement # Member2StatementFromVariableStatement
    | expressionStatement # Member2StatementFromExpressionStatement
    | returnStatement # Member2StatementFromReturnStatement
    | breakStatement # Member2StatementFromBreakStatement
    | continueStatement # Member2StatementFromContinueStatement
    | throwStatement # Member2StatementFromThrowStatement
    | debuggerStatement # Member2StatementFromDebuggerStatement
    | emptyStatement # Member2StatementFromEmptyStatement
    ;


variableStatement
    : VAR variableDeclarationList eos # VariableStatementFromVAR
    | LET variableDeclarationList eos # VariableStatementFromLET
    | CONST constDeclarationList eos # VariableStatementFromCONST
    ;

variableDeclarationList
    : variableDeclaration (COMMA variableDeclaration)* # BuildVariableDeclarationList
    ;

variableDeclaration
    : bindingIdentifier (ASSIGN expression)? # VariableDeclarationFromBindingIdentifier
    | bindingPattern ASSIGN expression # VariableDeclarationFromBindingPattern
    ;

constDeclarationList
    : constDeclaration (COMMA constDeclaration)* # BuildConstDeclarationList
    ;

constDeclaration
    : bindingTarget ASSIGN expression # BuildConstDeclaration
    ;

bindingTarget
    : bindingIdentifier # BindingTargetFromBindingIdentifier
    | bindingPattern # BindingTargetFromBindingPattern
    ;

bindingIdentifier
    : identifier # BuildBindingIdentifier
    ;

bindingPattern
    : arrayBindingPattern # BindingPatternFromArrayBindingPattern
    | objectBindingPattern # BindingPatternFromObjectBindingPattern
    ;


arrayBindingPattern
    : LBRACKET
      (bindingElement? COMMA)*
      (bindingElement | bindingRestElement)?
      RBRACKET # BuildArrayBindingPattern
    ;

bindingRestElement
    : ELLIPSIS bindingIdentifier # BuildBindingRestElement
    ;


objectBindingPattern
    : LBRACE
      (
          bindingProperty (COMMA bindingProperty)*
          (COMMA ELLIPSIS bindingIdentifier)?
        | ELLIPSIS bindingIdentifier
      )?
      RBRACE # BuildObjectBindingPattern
    ;

bindingProperty
    : bindingPropertyName COLON bindingElement # BindingPropertyFromBindingPropertyName
    | bindingIdentifier (ASSIGN expression)? # BindingPropertyFromBindingIdentifier
    ;

bindingPropertyName
    : identifierName # BindingPropertyNameFromIdentifierName
    | STRING # BindingPropertyNameFromSTRING
    | numericLiteral # BindingPropertyNameFromNumericLiteral
    | LBRACKET expression RBRACKET # BindingPropertyNameFromLBRACKET
    ;

bindingElement
    : bindingTarget (ASSIGN expression)? # BuildBindingElement
    ;



forDeclaration
    : (VAR | LET | CONST) forBinding # BuildForDeclaration
    ;

forBinding
    : bindingTarget # BuildForBinding
    ;

expressionStatement
    : {_input.LA(1) != CLASS}? expressionSequence eos # BuildExpressionStatement
    ;

returnStatement
    : RETURN ({!lineTerminatorAhead()}? expressionSequence)? eos # BuildReturnStatement
    ;

breakStatement
    : BREAK ({!lineTerminatorAhead()}? IDENTIFIER)? eos # BuildBreakStatement
    ;

continueStatement
    : CONTINUE ({!lineTerminatorAhead()}? IDENTIFIER)? eos # BuildContinueStatement
    ;

throwStatement
    : THROW {!lineTerminatorAhead()}? expressionSequence eos # BuildThrowStatement
    ;

debuggerStatement
    : DEBUGGER eos # BuildDebuggerStatement
    ;

emptyStatement
    : SEMICOLON # BuildEmptyStatement
    ;


eos
    : SEMICOLON # EosFromSEMICOLON
    | {
        lineTerminatorAhead()
        || closeBrace()
        || getCurrentToken().getType() == org.antlr.v4.runtime.Token.EOF
      }? # EosFromLineTerminatorAhead
    ;

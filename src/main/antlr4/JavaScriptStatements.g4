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
    : member2Statement* EOF
    ;

member2Statement
    : variableStatement
    | expressionStatement
    | returnStatement
    | breakStatement
    | continueStatement
    | throwStatement
    | debuggerStatement
    | emptyStatement
    ;


variableStatement
    : VAR variableDeclarationList eos
    | LET variableDeclarationList eos
    | CONST constDeclarationList eos
    ;

variableDeclarationList
    : variableDeclaration (COMMA variableDeclaration)*
    ;

variableDeclaration
    : bindingIdentifier (ASSIGN expression)?
    | bindingPattern ASSIGN expression
    ;

constDeclarationList
    : constDeclaration (COMMA constDeclaration)*
    ;

constDeclaration
    : bindingTarget ASSIGN expression
    ;

bindingTarget
    : bindingIdentifier
    | bindingPattern
    ;

bindingIdentifier
    : identifier
    ;

bindingPattern
    : arrayBindingPattern
    | objectBindingPattern
    ;


arrayBindingPattern
    : LBRACKET
      (bindingElement? COMMA)*
      (bindingElement | bindingRestElement)?
      RBRACKET
    ;

bindingRestElement
    : ELLIPSIS bindingIdentifier
    ;


objectBindingPattern
    : LBRACE
      (
          bindingProperty (COMMA bindingProperty)*
          (COMMA ELLIPSIS bindingIdentifier)?
        | ELLIPSIS bindingIdentifier
      )?
      RBRACE
    ;

bindingProperty
    : bindingPropertyName COLON bindingElement
    | bindingIdentifier (ASSIGN expression)?
    ;

bindingPropertyName
    : identifierName
    | STRING
    | numericLiteral
    | LBRACKET expression RBRACKET
    ;

bindingElement
    : bindingTarget (ASSIGN expression)?
    ;



forDeclaration
    : (VAR | LET | CONST) forBinding
    ;

forBinding
    : bindingTarget
    ;

expressionStatement
    : {_input.LA(1) != CLASS}? expressionSequence eos
    ;

returnStatement
    : RETURN ({!lineTerminatorAhead()}? expressionSequence)? eos
    ;

breakStatement
    : BREAK ({!lineTerminatorAhead()}? IDENTIFIER)? eos
    ;

continueStatement
    : CONTINUE ({!lineTerminatorAhead()}? IDENTIFIER)? eos
    ;

throwStatement
    : THROW {!lineTerminatorAhead()}? expressionSequence eos
    ;

debuggerStatement
    : DEBUGGER eos
    ;

emptyStatement
    : SEMICOLON
    ;


eos
    : SEMICOLON
    | {
        lineTerminatorAhead()
        || closeBrace()
        || getCurrentToken().getType() == org.antlr.v4.runtime.Token.EOF
      }?
    ;
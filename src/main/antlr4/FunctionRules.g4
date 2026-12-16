
parser grammar FunctionRules;

import JavaScriptStatements;

// =====================================================
// 1. Function Declaration
// =====================================================

functionDeclaration
    : FUNCTION MUL? IDENTIFIER formalParameters functionBody
    ;

// =====================================================
// 2. Function Expression
// =====================================================

functionExpression
    : FUNCTION MUL? IDENTIFIER? formalParameters functionBody
    | asyncFunctionExpression
    ;

// =====================================================
// 3. Function Parameters
// =====================================================

formalParameters
    : LPAREN formalParameterList? RPAREN
    ;

formalParameterList
    : restParameter
    | formalParameter (COMMA formalParameter)*
      (COMMA restParameter | COMMA)?
    ;

formalParameter
    : bindingTarget (ASSIGN expression)?
    ;

restParameter
    : ELLIPSIS bindingTarget
    ;

// =====================================================
// 4. Function Body
// =====================================================

functionBody
    : LBRACE statementList? RBRACE
    ;

// =====================================================
// 5. Arrow Functions
// =====================================================
arrowFunction
    : {asyncAhead()}? IDENTIFIER arrowParameters ARROW arrowBody
        # AsyncArrowFunction

    | arrowParameters ARROW arrowBody
        # OrdinaryArrowFunction
    ;

arrowParameters
    : bindingIdentifier
    | formalParameters
    ;

arrowBody
    : functionBody
    | expression
    ;

// =====================================================
// 6. Async Functions
// =====================================================
asyncFunctionDeclaration
    : {asyncAhead()}? IDENTIFIER FUNCTION
      MUL? IDENTIFIER formalParameters functionBody
    ;

asyncFunctionExpression
    : {asyncAhead()}? IDENTIFIER FUNCTION
      MUL? IDENTIFIER? formalParameters functionBody
    ;

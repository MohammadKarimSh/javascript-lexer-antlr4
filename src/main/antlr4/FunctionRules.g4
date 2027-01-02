
parser grammar FunctionRules;

import JavaScriptStatements;

// =====================================================
// 1. Function Declaration
// =====================================================

functionDeclaration
    : FUNCTION MUL? IDENTIFIER formalParameters functionBody # BuildFunctionDeclaration
    ;

// =====================================================
// 2. Function Expression
// =====================================================

functionExpression
    : FUNCTION MUL? IDENTIFIER? formalParameters functionBody # FunctionExpressionFromFUNCTION
    | asyncFunctionExpression # FunctionExpressionFromAsyncFunctionExpression
    ;

// =====================================================
// 3. Function Parameters
// =====================================================

formalParameters
    : LPAREN formalParameterList? RPAREN # BuildFormalParameters
    ;

formalParameterList
    : restParameter # FormalParameterListFromRestParameter
    | formalParameter (COMMA formalParameter)*
      (COMMA restParameter | COMMA)? # FormalParameterListFromFormalParameter
    ;

formalParameter
    : bindingTarget (ASSIGN expression)? # BuildFormalParameter
    ;

restParameter
    : ELLIPSIS bindingTarget # BuildRestParameter
    ;

// =====================================================
// 4. Function Body
// =====================================================

functionBody
    : LBRACE statementList? RBRACE # BuildFunctionBody
    ;

// =====================================================
// 5. Arrow Functions
// =====================================================
arrowFunction
    : {asyncAhead()}? IDENTIFIER arrowParameters ARROW arrowBody # AsyncArrowFunction
    | arrowParameters ARROW arrowBody # OrdinaryArrowFunction
    ;

arrowParameters
    : bindingIdentifier # ArrowParametersFromBindingIdentifier
    | formalParameters # ArrowParametersFromFormalParameters
    ;

arrowBody
    : functionBody # ArrowBodyFromFunctionBody
    | expression # ArrowBodyFromExpression
    ;

// =====================================================
// 6. Async Functions
// =====================================================
asyncFunctionDeclaration
    : {asyncAhead()}? IDENTIFIER FUNCTION
      MUL? IDENTIFIER formalParameters functionBody # BuildAsyncFunctionDeclaration
    ;

asyncFunctionExpression
    : {asyncAhead()}? IDENTIFIER FUNCTION
      MUL? IDENTIFIER? formalParameters functionBody # BuildAsyncFunctionExpression
    ;

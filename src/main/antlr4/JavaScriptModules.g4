parser grammar JavaScriptModules;

options { tokenVocab = JavaScriptLexer; }

importDeclaration
    : IMPORT (STRING | importClause fromClause) eos
    ;

importClause
    : bindingIdentifier (COMMA (namespaceImport | namedImports))?
    | namespaceImport
    | namedImports
    ;

namespaceImport : MUL asKeyword bindingIdentifier ;
namedImports : LBRACE (importSpecifier (COMMA importSpecifier)* COMMA?)? RBRACE ;
importSpecifier
    : bindingIdentifier
    | moduleName asKeyword bindingIdentifier
    ;

exportDeclaration
    : EXPORT (variableStatement | classDeclaration | functionDeclaration | asyncFunctionDeclaration)
    | EXPORT DEFAULT (classExpression | functionExpression | expression eos)
    | EXPORT MUL (asKeyword moduleName)? fromClause eos
    | EXPORT LBRACE (exportSpecifier (COMMA exportSpecifier)* COMMA?)? RBRACE fromClause? eos
    ;

exportSpecifier : moduleName (asKeyword moduleName)? ;
moduleName : identifierName | STRING ;
asKeyword : {"as".equals(_input.LT(1).getText())}? IDENTIFIER ;
fromClause : {"from".equals(_input.LT(1).getText())}? IDENTIFIER STRING ;

dynamicImport : IMPORT LPAREN expression (COMMA expression)? COMMA? RPAREN ;
importMeta : IMPORT DOT {"meta".equals(_input.LT(1).getText())}? IDENTIFIER ;

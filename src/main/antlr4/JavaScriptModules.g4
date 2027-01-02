parser grammar JavaScriptModules;

options { tokenVocab = JavaScriptLexer; }

importDeclaration
    : IMPORT (STRING | importClause fromClause) eos # BuildImportDeclaration
    ;

importClause
    : bindingIdentifier (COMMA (namespaceImport | namedImports))? # ImportClauseFromBindingIdentifier
    | namespaceImport # ImportClauseFromNamespaceImport
    | namedImports # ImportClauseFromNamedImports
    ;

namespaceImport
    : MUL asKeyword bindingIdentifier # BuildNamespaceImport
    ;
namedImports
    : LBRACE (importSpecifier (COMMA importSpecifier)* COMMA?)? RBRACE # BuildNamedImports
    ;
importSpecifier
    : bindingIdentifier # ImportSpecifierFromBindingIdentifier
    | moduleName asKeyword bindingIdentifier # ImportSpecifierFromModuleName
    ;

exportDeclaration
    : EXPORT (variableStatement | classDeclaration | functionDeclaration | asyncFunctionDeclaration) # ExportDefinition
    | EXPORT DEFAULT (classExpression | functionExpression | expression eos) # ExportDefault
    | EXPORT MUL (asKeyword moduleName)? fromClause eos # ExportAll
    | EXPORT LBRACE (exportSpecifier (COMMA exportSpecifier)* COMMA?)? RBRACE fromClause? eos # ExportNamed
    ;

exportSpecifier
    : moduleName (asKeyword moduleName)? # BuildExportSpecifier
    ;
moduleName
    : identifierName # ModuleNameFromIdentifierName
    | STRING # ModuleNameFromSTRING
    ;
asKeyword
    : {"as".equals(_input.LT(1).getText())}? IDENTIFIER # BuildAsKeyword
    ;
fromClause
    : {"from".equals(_input.LT(1).getText())}? IDENTIFIER STRING # BuildFromClause
    ;

dynamicImport
    : IMPORT LPAREN expression (COMMA expression)? COMMA? RPAREN # BuildDynamicImport
    ;
importMeta
    : IMPORT DOT {"meta".equals(_input.LT(1).getText())}? IDENTIFIER # BuildImportMeta
    ;

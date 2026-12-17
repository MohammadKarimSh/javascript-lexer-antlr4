parser grammar JavaScriptClasses;

options {
    tokenVocab = JavaScriptLexer;
}

classDeclaration
    : CLASS bindingIdentifier classTail
    ;

classExpression
    : CLASS bindingIdentifier? classTail
    ;

classTail
    : (EXTENDS expression)? classBody
    ;

classBody
    : LBRACE classElement* RBRACE
    ;

classElement
    : SEMICOLON
    | classStaticModifier? classMember
    ;

classStaticModifier
    : {"static".equals(_input.LT(1).getText())}?
      IDENTIFIER
    ;

classMember
    : classConstructor
    | classGetter
    | classSetter
    | classMethod
    | classField
    ;

classConstructor
    : {"constructor".equals(_input.LT(1).getText())}?
      IDENTIFIER formalParameters functionBody
    ;

classMethod
    : MUL? classMemberName
      formalParameters functionBody
    ;

classGetter
    : {"get".equals(_input.LT(1).getText())}?
      IDENTIFIER classMemberName
      LPAREN RPAREN functionBody
    ;

classSetter
    : {"set".equals(_input.LT(1).getText())}?
      IDENTIFIER classMemberName
      LPAREN formalParameter RPAREN functionBody
    ;

classField
    : classMemberName (ASSIGN expression)? eos
    ;

classMemberName
    : propertyName
    | PRIVATE_IDENTIFIER
    ;

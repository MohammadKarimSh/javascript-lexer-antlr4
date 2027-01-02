parser grammar JavaScriptClasses;

options {
    tokenVocab = JavaScriptLexer;
}

classDeclaration
    : CLASS bindingIdentifier classTail # BuildClassDeclaration
    ;

classExpression
    : CLASS bindingIdentifier? classTail # BuildClassExpression
    ;

classTail
    : (EXTENDS expression)? classBody # BuildClassTail
    ;

classBody
    : LBRACE classElement* RBRACE # BuildClassBody
    ;

classElement
    : SEMICOLON # ClassElementFromSEMICOLON
    | classStaticModifier? classMember # ClassElementFromClassStaticModifier
    ;

classStaticModifier
    : {"static".equals(_input.LT(1).getText())}?
      IDENTIFIER # BuildClassStaticModifier
    ;

classMember
    : classConstructor # ClassMemberFromClassConstructor
    | classGetter # ClassMemberFromClassGetter
    | classSetter # ClassMemberFromClassSetter
    | classMethod # ClassMemberFromClassMethod
    | classField # ClassMemberFromClassField
    ;

classConstructor
    : {"constructor".equals(_input.LT(1).getText())}?
      IDENTIFIER formalParameters functionBody # BuildClassConstructor
    ;

classMethod
    : MUL? classMemberName
      formalParameters functionBody # BuildClassMethod
    ;

classGetter
    : {"get".equals(_input.LT(1).getText())}?
      IDENTIFIER classMemberName
      LPAREN RPAREN functionBody # BuildClassGetter
    ;

classSetter
    : {"set".equals(_input.LT(1).getText())}?
      IDENTIFIER classMemberName
      LPAREN formalParameter RPAREN functionBody # BuildClassSetter
    ;

classField
    : classMemberName (ASSIGN expression)? eos # BuildClassField
    ;

classMemberName
    : propertyName # ClassMemberNameFromPropertyName
    | PRIVATE_IDENTIFIER # ClassMemberNameFromPRIVATE_IDENTIFIER
    ;

parser grammar JavaScriptStatements;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

@header {
import com.compiler.parser.engine.JavaScriptParserBase;
}

import ExpressionRules;


// قاعدة مؤقتة للاختبار المحلي فقط
statementsEntry
    : member2Statement* EOF
    ;

// القاعدة التي سيستدعيها JavaScriptParser الأساسي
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


// تصريحات var وlet وconst العادية.
variableStatement
    : VAR variableDeclarationList eos
    | LET variableDeclarationList eos
    | CONST constDeclarationList eos
    ;

variableDeclarationList
    : variableDeclaration (COMMA variableDeclaration)*
    ;

// var وlet يسمحان بترك قيمة التهيئة عند استخدام اسم عادي.
// أما BindingPattern مثل [a,b] أو {x} فيحتاج قيمة تهيئة.
variableDeclaration
    : bindingIdentifier (ASSIGN expression)?
    | bindingPattern ASSIGN expression
    ;

constDeclarationList
    : constDeclaration (COMMA constDeclaration)*
    ;

// const يحتاج قيمة تهيئة، سواء كان الاسم عاديًا أو نمطًا.
constDeclaration
    : bindingTarget ASSIGN expression
    ;

bindingTarget
    : bindingIdentifier
    | bindingPattern
    ;

// نستخدم identifier الموجودة في ExpressionRules.g4.
// فيها IDENTIFIER وLET وAWAIT وYIELD حسب قواعد مشروعكم.
bindingIdentifier
    : identifier
    ;

bindingPattern
    : arrayBindingPattern
    | objectBindingPattern
    ;

// أمثلة:
// [a, b]
// [a, , b]
// [a = 1, ...rest]
// [first, {name}, ...remaining]
arrayBindingPattern
    : LBRACKET
      (bindingElement? COMMA)*
      (bindingElement | bindingRestElement)?
      RBRACKET
    ;

bindingRestElement
    : ELLIPSIS bindingIdentifier
    ;

// أمثلة:
// {x}
// {x: newName}
// {x = defaultValue}
// {nested: {name}, ...rest}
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


// يستعملها العضو 3 في for-in وfor-of.
// الصيغة هنا بلا initializer عمدًا:
// for (const item of items)
// for (let [a, b] of pairs)
// for (var {x} in object)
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


// فاصلة منقوطة مكتوبة، أو موضع تسمح فيه قواعد المشروع بالإدراج التلقائي.
eos
    : SEMICOLON
    | {
        lineTerminatorAhead()
        || closeBrace()
        || getCurrentToken().getType() == org.antlr.v4.runtime.Token.EOF
      }?
    ;
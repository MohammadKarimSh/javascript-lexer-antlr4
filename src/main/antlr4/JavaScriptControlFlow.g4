parser grammar JavaScriptControlFlow;

options {
    tokenVocab = JavaScriptLexer;
}

// ===================== Member 3: Control Flow =====================

// if / else
ifStatement
    : IF LPAREN expressionSequence RPAREN statement (ELSE statement)? # BuildIfStatement
    ;

// switch / case / default
switchStatement
    : SWITCH LPAREN expressionSequence RPAREN
      LBRACE caseClause* (defaultClause caseClause*)? RBRACE # BuildSwitchStatement
    ;

caseClause
    : CASE expressionSequence COLON statement* # BuildCaseClause
    ;

defaultClause
    : DEFAULT COLON statement* # BuildDefaultClause
    ;

// for
forStatement
    : FOR LPAREN forInitializer? SEMICOLON
      test=expressionSequence? SEMICOLON
      update=expressionSequence?
      RPAREN statement # BuildForStatement
    ;

forInitializer
    : VAR variableDeclarationList # ForInitializerFromVAR
    | LET variableDeclarationList # ForInitializerFromLET
    | CONST constDeclarationList # ForInitializerFromCONST
    | expressionSequence # ForInitializerFromExpressionSequence
    ;

// for-in
forInStatement
    : FOR LPAREN (forDeclaration | expression) IN expressionSequence RPAREN statement # BuildForInStatement
    ;

// for-of / for await-of
forOfStatement
    : FOR AWAIT? LPAREN (forDeclaration | expression) OF expression RPAREN statement # BuildForOfStatement
    ;

// while
whileStatement
    : WHILE LPAREN expressionSequence RPAREN statement # BuildWhileStatement
    ;

// do-while
doWhileStatement
    : DO statement WHILE LPAREN expressionSequence RPAREN SEMICOLON? # BuildDoWhileStatement
    ;

// block
block
    : LBRACE statement* RBRACE # BuildBlock
    ;

// labels
labelledStatement
    : identifier COLON statement # BuildLabelledStatement
    ;

// try / catch / finally
tryStatement
    : TRY block
      (
          CATCH (LPAREN catchParameter RPAREN)? block (FINALLY block)?
        | FINALLY block
      ) # BuildTryStatement
    ;

catchParameter
    : bindingIdentifier # CatchParameterFromBindingIdentifier
    | bindingPattern # CatchParameterFromBindingPattern
    ;

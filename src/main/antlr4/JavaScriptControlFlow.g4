parser grammar JavaScriptControlFlow;

options {
    tokenVocab = JavaScriptLexer;
}

// ===================== Member 3: Control Flow =====================

// if / else
ifStatement
    : IF LPAREN expressionSequence RPAREN statement (ELSE statement)?
    ;

// switch / case / default
switchStatement
    : SWITCH LPAREN expressionSequence RPAREN
      LBRACE caseClause* (defaultClause caseClause*)? RBRACE
    ;

caseClause
    : CASE expressionSequence COLON statement*
    ;

defaultClause
    : DEFAULT COLON statement*
    ;

// for
forStatement
    : FOR LPAREN forInitializer? SEMICOLON
      expressionSequence? SEMICOLON
      expressionSequence?
      RPAREN statement
    ;

forInitializer
    : VAR variableDeclarationList
    | LET variableDeclarationList
    | CONST constDeclarationList
    | expressionSequence
    ;

// for-in
forInStatement
    : FOR LPAREN (forDeclaration | expression) IN expressionSequence RPAREN statement
    ;

// for-of / for await-of
forOfStatement
    : FOR AWAIT? LPAREN (forDeclaration | expression) OF expression RPAREN statement
    ;

// while
whileStatement
    : WHILE LPAREN expressionSequence RPAREN statement
    ;

// do-while
doWhileStatement
    : DO statement WHILE LPAREN expressionSequence RPAREN SEMICOLON?
    ;

// block
block
    : LBRACE statement* RBRACE
    ;

// labels
labelledStatement
    : identifier COLON statement
    ;

// try / catch / finally
tryStatement
    : TRY block
      (
          CATCH (LPAREN catchParameter RPAREN)? block (FINALLY block)?
        | FINALLY block
      )
    ;

catchParameter
    : bindingIdentifier
    | bindingPattern
    ;
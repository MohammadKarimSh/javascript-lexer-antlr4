parser grammar JavaScriptControlFlow;

options {
    tokenVocab = JavaScriptLexer;
}

// ===================== Member 3: Control Flow =====================

// if / else
ifStatement
    : IF LPAREN expression RPAREN statement
      (ELSE statement)?
    ;

// switch / case / default
switchStatement
    : SWITCH LPAREN expression RPAREN
      LBRACE switchClause* RBRACE
    ;

switchClause
    : CASE expression COLON statement*
    | DEFAULT COLON statement*
    ;

// for loop
forStatement
    : FOR LPAREN expression? SEMICOLON
      expression? SEMICOLON expression?
      RPAREN statement
    ;
// for-in loop
forInStatement
    : FOR LPAREN expression IN expression RPAREN statement
    ;

// for-of loop
forOfStatement
    : FOR LPAREN expression OF expression RPAREN statement
    ;

// while loop
whileStatement
    : WHILE LPAREN expression RPAREN statement
    ;

// do-while loop
doWhileStatement
    : DO statement WHILE LPAREN expression RPAREN SEMICOLON
    ;

// block
block
    : LBRACE statement* RBRACE
    ;

// try / catch / finally
tryStatement
    : TRY block
      CATCH LPAREN IDENTIFIER RPAREN block
      (FINALLY block)?
    | TRY block
      FINALLY block
    ;


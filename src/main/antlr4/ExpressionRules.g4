parser grammar ExpressionRules;

options {
    tokenVocab = JavaScriptLexer;
    superClass = JavaScriptParserBase;
}

@header {
import com.compiler.parser.engine.JavaScriptParserBase;
}

// comma operator
expressionSequence
    : expression (COMMA expression)*
    ;

expression
    // level 1: member access / index / call
    : expression DOT (identifierName | PRIVATE_IDENTIFIER)
    | expression OPTIONAL_CHAIN
          ( identifierName
          | PRIVATE_IDENTIFIER
          | LBRACKET expressionSequence RBRACKET
          | arguments )
    | expression LBRACKET expressionSequence RBRACKET
    | expression arguments
    // level 2: postfix
    | expression {!lineTerminatorAhead()}? (INC | DEC)
    // level 3: unary (right)
    | (NOT | BIT_NOT | PLUS | MINUS | INC | DEC
       | TYPEOF | VOID | DELETE | AWAIT) expression
    // level 4: exponent (right)
    | <assoc=right> expression POW expression
    // level 5
    | expression (MUL | DIV | MOD) expression
    // level 6
    | expression (PLUS | MINUS) expression
    // shift
    | expression (LSHIFT | RSHIFT | URSHIFT) expression
    // level 7: relational
    | expression (LT | GT | LE | GE | INSTANCEOF | IN) expression
    // level 8: equality
    | expression (EQ | NEQ | STRICT_EQ | STRICT_NEQ) expression
    // bitwise
    | expression BIT_AND expression
    | expression BIT_XOR expression
    | expression BIT_OR expression
    // level 9
    | expression AND expression
    // level 10
    | expression OR expression
    | expression NULLISH expression
    // level 11: conditional (right)
    | <assoc=right> expression QUESTION expression COLON expression
    // level 12: assignment (right)
    | <assoc=right> expression assignmentOperator expression
    // base case
    | primary
    ;

assignmentOperator
    : ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN | MUL_ASSIGN | DIV_ASSIGN
    | MOD_ASSIGN | POW_ASSIGN | LSHIFT_ASSIGN | RSHIFT_ASSIGN
    | URSHIFT_ASSIGN | AND_ASSIGN | OR_ASSIGN | XOR_ASSIGN
    | LAND_ASSIGN | LOR_ASSIGN | NULLISH_ASSIGN
    ;

arguments
    : LPAREN (argument (COMMA argument)* COMMA?)? RPAREN
    ;

argument
    : ELLIPSIS? expression
    ;

primary
    : arrowFunction
    | functionExpression
    | classExpression
    | dynamicImport
    | importMeta
    | newExpression
    | templateLiteral
    | arrayLiteral
    | objectLiteral
    | THIS
    | SUPER
    | literal
    | yieldExpression
    | identifier
    | LPAREN expressionSequence RPAREN
    ;

yieldExpression
    : YIELD ({!lineTerminatorAhead()}? MUL? expression)?
    ;

newExpression
    : NEW newTarget arguments?
    ;

newTarget
    : primary
      ( DOT (identifierName | PRIVATE_IDENTIFIER)
      | LBRACKET expressionSequence RBRACKET )*
    ;

literal
    : NULL_LITERAL
    | BOOLEAN_LITERAL
    | STRING
    | REGEX
    | numericLiteral
    ;

numericLiteral
    : INTEGER | FLOAT | HEX_NUMBER | OCTAL_NUMBER | BINARY_NUMBER | BIGINT
    ;

arrayLiteral
    : LBRACKET (arrayElement? COMMA)* arrayElement? RBRACKET
    ;

arrayElement
    : ELLIPSIS? expression
    ;

objectLiteral
    : LBRACE (propertyAssignment (COMMA propertyAssignment)* COMMA?)? RBRACE
    ;

propertyAssignment
    : {_input.LT(1).getText().equals("get") || _input.LT(1).getText().equals("set")}?
          IDENTIFIER propertyName LPAREN formalParameterList? RPAREN functionBody
    | propertyName COLON expression
    | propertyName LPAREN formalParameterList? RPAREN functionBody
    | ELLIPSIS expression
    | identifier
    ;

propertyName
    : identifierName
    | STRING
    | numericLiteral
    | LBRACKET expression RBRACKET
    ;

identifier
    : IDENTIFIER | LET | AWAIT | YIELD | OF
    ;

identifierName
    : IDENTIFIER
    | BREAK | CASE | CATCH | CLASS | CONTINUE | DEBUGGER | DEFAULT | DELETE
    | DO | ELSE | ENUM | EXPORT | EXTENDS | FINALLY | FOR | FUNCTION | IF
    | IMPORT | IN | INSTANCEOF | NEW | RETURN | SUPER | SWITCH | THIS | THROW
    | TRY | TYPEOF | VOID | WHILE | WITH | AWAIT | YIELD
    | VAR | LET | CONST | BOOLEAN_LITERAL | NULL_LITERAL
    | OF
    ;

// Template literals (لسا ما لقيت لهم تعريف عند حدا ثاني)
templateLiteral
    : TEMPLATE_START templateLiteralPart* TEMPLATE_END
    ;

templateLiteralPart
    : TEMPLATE_TEXT
    | TEMPLATE_EXPR_START expressionSequence TEMPLATE_EXPR_END
    ;
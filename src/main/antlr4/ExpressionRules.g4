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
    : expression (COMMA expression)* # BuildExpressionSequence
    ;

expression
    : expression DOT (identifierName | PRIVATE_IDENTIFIER) # DotMemberExpr
    | expression OPTIONAL_CHAIN
          ( identifierName
          | PRIVATE_IDENTIFIER
          | LBRACKET expressionSequence RBRACKET
          | arguments ) # OptionalChainExpr
    | expression LBRACKET expressionSequence RBRACKET # ComputedMemberExpr
    | expression arguments # CallExpr
    | expression {!lineTerminatorAhead()}? op=(INC | DEC) # PostfixExpr
    | op=(NOT | BIT_NOT | PLUS | MINUS | INC | DEC
       | TYPEOF | VOID | DELETE | AWAIT) expression # PrefixExpr
    | <assoc=right> expression POW expression # PowerExpr
    | expression op=(MUL | DIV | MOD) expression # ProductExpr
    | expression op=(PLUS | MINUS) expression # SumExpr
    | expression op=(LSHIFT | RSHIFT | URSHIFT) expression # ShiftExpr
    | expression op=(LT | GT | LE | GE | INSTANCEOF | IN) expression # RelationExpr
    | expression op=(EQ | NEQ | STRICT_EQ | STRICT_NEQ) expression # EqualityExpr
    | expression BIT_AND expression # BitAndExpr
    | expression BIT_XOR expression # BitXorExpr
    | expression BIT_OR expression # BitOrExpr
    | expression AND expression # LogicalAndExpr
    | expression OR expression # LogicalOrExpr
    | expression NULLISH expression # CoalesceExpr
    | <assoc=right> expression (QUESTION expression COLON | assignmentOperator) expression # AssignmentOrConditionalExpr
    | primary # PrimaryValueExpr
    ;

assignmentOperator
    : (ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN | MUL_ASSIGN | DIV_ASSIGN
    | MOD_ASSIGN | POW_ASSIGN | LSHIFT_ASSIGN | RSHIFT_ASSIGN
    | URSHIFT_ASSIGN | AND_ASSIGN | OR_ASSIGN | XOR_ASSIGN
    | LAND_ASSIGN | LOR_ASSIGN | NULLISH_ASSIGN) # BuildAssignmentOperator
    ;

arguments
    : LPAREN (argument (COMMA argument)* COMMA?)? RPAREN # BuildArguments
    ;

argument
    : ELLIPSIS? expression # BuildArgument
    ;

primary
    : arrowFunction # PrimaryFromArrowFunction
    | functionExpression # PrimaryFromFunctionExpression
    | classExpression # PrimaryFromClassExpression
    | dynamicImport # PrimaryFromDynamicImport
    | importMeta # PrimaryFromImportMeta
    | newExpression # PrimaryFromNewExpression
    | templateLiteral # PrimaryFromTemplateLiteral
    | arrayLiteral # PrimaryFromArrayLiteral
    | objectLiteral # PrimaryFromObjectLiteral
    | THIS # PrimaryFromTHIS
    | SUPER # PrimaryFromSUPER
    | literal # PrimaryFromLiteral
    | yieldExpression # PrimaryFromYieldExpression
    | identifier # PrimaryFromIdentifier
    | LPAREN expressionSequence RPAREN # PrimaryFromLPAREN
    ;

yieldExpression
    : YIELD ({!lineTerminatorAhead()}? MUL? expression)? # BuildYieldExpression
    ;

newExpression
    : NEW newTarget arguments? # BuildNewExpression
    ;

newTarget
    : primary
      ( DOT (identifierName | PRIVATE_IDENTIFIER)
      | LBRACKET expressionSequence RBRACKET )* # BuildNewTarget
    ;

literal
    : NULL_LITERAL # LiteralFromNULL_LITERAL
    | BOOLEAN_LITERAL # LiteralFromBOOLEAN_LITERAL
    | STRING # LiteralFromSTRING
    | REGEX # LiteralFromREGEX
    | numericLiteral # LiteralFromNumericLiteral
    ;

numericLiteral
    : (INTEGER | FLOAT | HEX_NUMBER | OCTAL_NUMBER | BINARY_NUMBER | BIGINT) # BuildNumericLiteral
    ;

arrayLiteral
    : LBRACKET (arrayElement? COMMA)* arrayElement? RBRACKET # BuildArrayLiteral
    ;

arrayElement
    : ELLIPSIS? expression # BuildArrayElement
    ;

objectLiteral
    : LBRACE (propertyAssignment (COMMA propertyAssignment)* COMMA?)? RBRACE # BuildObjectLiteral
    ;

propertyAssignment
    : {_input.LT(1).getText().equals("get") || _input.LT(1).getText().equals("set")}?
          IDENTIFIER propertyName LPAREN formalParameterList? RPAREN functionBody # AccessorProperty
    | propertyName COLON expression # ValueProperty
    | propertyName LPAREN formalParameterList? RPAREN functionBody # MethodProperty
    | ELLIPSIS expression # SpreadProperty
    | identifier # ShortProperty
    ;

propertyName
    : identifierName # PropertyNameFromIdentifierName
    | STRING # PropertyNameFromSTRING
    | numericLiteral # PropertyNameFromNumericLiteral
    | LBRACKET expression RBRACKET # PropertyNameFromLBRACKET
    ;

identifier
    : (IDENTIFIER | LET | AWAIT | YIELD | OF) # BuildIdentifier
    ;

identifierName
    : (IDENTIFIER
    | BREAK | CASE | CATCH | CLASS | CONTINUE | DEBUGGER | DEFAULT | DELETE
    | DO | ELSE | ENUM | EXPORT | EXTENDS | FINALLY | FOR | FUNCTION | IF
    | IMPORT | IN | INSTANCEOF | NEW | RETURN | SUPER | SWITCH | THIS | THROW
    | TRY | TYPEOF | VOID | WHILE | WITH | AWAIT | YIELD
    | VAR | LET | CONST | BOOLEAN_LITERAL | NULL_LITERAL
    | OF) # BuildIdentifierName
    ;

// Template literals (لسا ما لقيت لهم تعريف عند حدا ثاني)
templateLiteral
    : TEMPLATE_START templateLiteralPart* TEMPLATE_END # BuildTemplateLiteral
    ;

templateLiteralPart
    : TEMPLATE_TEXT # TemplateLiteralPartFromTEMPLATE_TEXT
    | TEMPLATE_EXPR_START expressionSequence TEMPLATE_EXPR_END # TemplateLiteralPartFromTEMPLATE_EXPR_START
    ;

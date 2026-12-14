lexer grammar JavaScriptLexer;
tokens { TEMPLATE_EXPR_END }
@members {
    private final java.util.Deque<Integer> templateBraceDepth =
        new java.util.ArrayDeque<>();

    @Override
    public Token nextToken() {
        Token token = super.nextToken();

        if (token != null && token.getType() != Token.EOF) {
            updateLinePosition(token.getText());
        }

        return token;
    }

    private void updateLinePosition(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }

        int extraLines = 0;
        int lastExtraTerminatorEnd = -1;

        for (int i = 0; i < text.length();) {
            int cp = text.codePointAt(i);
            int width = Character.charCount(cp);
            int nextIndex = i + width;

            if (cp == '\r') {
                boolean followedByLF =
                    nextIndex < text.length()
                    && text.codePointAt(nextIndex) == '\n';

                if (!followedByLF) {
                    extraLines++;
                    lastExtraTerminatorEnd = nextIndex;
                }
            }
            else if (cp == 0x2028 || cp == 0x2029) {
                extraLines++;
                lastExtraTerminatorEnd = nextIndex;
            }
            else if (cp == '\n') {
                // ANTLR already counts LF and resets the column.
                lastExtraTerminatorEnd = -1;
            }

            i = nextIndex;
        }

        if (extraLines > 0) {
            setLine(getLine() + extraLines);

            if (lastExtraTerminatorEnd >= 0) {
                setCharPositionInLine(
                    text.codePointCount(
                        lastExtraTerminatorEnd,
                        text.length()
                    )
                );
            }
        }
    }
}

// 1. Reserved Keywords

BREAK      : 'break' ;
CASE       : 'case' ;
CATCH      : 'catch' ;
CLASS      : 'class' ;
CONTINUE   : 'continue' ;
DEBUGGER   : 'debugger' ;
DEFAULT    : 'default' ;
DELETE     : 'delete' ;
DO         : 'do' ;
ELSE       : 'else' ;
ENUM       : 'enum' ;
EXPORT     : 'export' ;
EXTENDS    : 'extends' ;
FINALLY    : 'finally' ;
FOR        : 'for' ;
FUNCTION   : 'function' ;
IF         : 'if' ;
IMPORT     : 'import' ;
IN         : 'in' ;
INSTANCEOF : 'instanceof' ;
NEW        : 'new' ;
RETURN     : 'return' ;
SUPER      : 'super' ;
SWITCH     : 'switch' ;
THIS       : 'this' ;
THROW      : 'throw' ;
TRY        : 'try' ;
TYPEOF     : 'typeof' ;
VOID       : 'void' ;
WHILE      : 'while' ;
WITH       : 'with' ;
AWAIT      : 'await' ;
YIELD      : 'yield' ;

// ================= 2. Variable declarations =================
VAR        : 'var' ;
LET        : 'let' ;
CONST      : 'const' ;

// ================= 3. Boolean / null =================
BOOLEAN_LITERAL : 'true' | 'false' ;
NULL_LITERAL    : 'null' ;

// ================= 4. Numbers =================
BIGINT
    : ( DEC_INT | HEX_BODY | OCT_BODY | BIN_BODY ) 'n'
    ;

HEX_NUMBER    : HEX_BODY ;
OCTAL_NUMBER  : OCT_BODY | '0' [0-7]+ ;
BINARY_NUMBER : BIN_BODY ;
INVALID_EXPONENT
    : (DEC_INT '.' DEC_DIGITS? | '.' DEC_DIGITS | DEC_INT)
      [eE] [+-]?
    ;
FLOAT
    : DEC_INT '.' DEC_DIGITS? EXPONENT?
    | '.' DEC_DIGITS EXPONENT?
    | DEC_INT EXPONENT
    ;

INTEGER : DEC_INT ;


INVALID_NUMBER
    : [0-9] [a-zA-Z0-9_]*
    | '.' [0-9] [a-zA-Z0-9_]*
    | [0-9]+ '.' [0-9]+ [a-zA-Z_] [a-zA-Z0-9_]*
    ;

fragment DEC_INT    : '0' | [1-9] ( '_'? [0-9] )* ;
fragment DEC_DIGITS : [0-9] ( '_'? [0-9] )* ;
fragment EXPONENT   : [eE] [+-]? DEC_DIGITS ;
fragment HEX_BODY   : '0' [xX] HEX_DIGIT ( '_'? HEX_DIGIT )* ;
fragment OCT_BODY   : '0' [oO] [0-7] ( '_'? [0-7] )* ;
fragment BIN_BODY   : '0' [bB] [01] ( '_'? [01] )* ;
fragment HEX_DIGIT  : [0-9a-fA-F] ;


// ================= 5. String literals =================

// Valid strings
STRING
    : '"' DQChar* '"'
    | '\'' SQChar* '\''
    ;

// Unclosed strings: stop at an unescaped line terminator or EOF
UNCLOSED_DOUBLE_STRING
    : '"' DQChar* '\\'? LineTerminator
    | '"' DQChar* '\\'? EOF
    ;

UNCLOSED_SINGLE_STRING
    : '\'' SQChar* '\\'? LineTerminator
    | '\'' SQChar* '\\'? EOF
    ;

// Characters allowed inside double-quoted strings
fragment DQChar
    : ~["\\\r\n]
    | '\\' LineTerminator       // Line continuation
    | '\\' ~[\r\n]             // Escape sequence
    ;

// Characters allowed inside single-quoted strings
fragment SQChar
    : ~['\\\r\n]
    | '\\' LineTerminator       // Line continuation
    | '\\' ~[\r\n]             // Escape sequence
    ;

// Supports LF, CRLF and CR
fragment LineTerminator
    : '\r\n'
    | '\r'
    | '\n'
    | '\u2028'
    | '\u2029'
    ;

// ================= 6. Template literals =================
// ================= 6. Template literals =================

TEMPLATE_START
    : '`' -> pushMode(TEMPLATE)
    ;
fragment Template
    : '`' TemplatePart* '`'
    ;

fragment TemplatePart
    : '\\' .
    | TemplateSubst
    | ~[`\\$]
    | '$'
    ;

fragment TemplateSubst
    : '${' SubstPart* '}'
    ;

fragment SubstPart
    : Template
    | '{' SubstPart* '}'
    | '"' DQChar* '"'
    | '\'' SQChar* '\''
    | '/*' .*? '*/'
    | '//' ~[\r\n]*
    | ~[{}`'"]
    ;
// ================= 7. Operators =================
// Assignment
ASSIGN          : '=' ;
PLUS_ASSIGN     : '+=' ;
MINUS_ASSIGN    : '-=' ;
MUL_ASSIGN      : '*=' ;
DIV_ASSIGN      : '/=' ;
MOD_ASSIGN      : '%=' ;
POW_ASSIGN      : '**=' ;
LSHIFT_ASSIGN   : '<<=' ;
RSHIFT_ASSIGN   : '>>=' ;
URSHIFT_ASSIGN  : '>>>=' ;
AND_ASSIGN      : '&=' ;
OR_ASSIGN       : '|=' ;
XOR_ASSIGN      : '^=' ;
LAND_ASSIGN     : '&&=' ;
LOR_ASSIGN      : '||=' ;
NULLISH_ASSIGN  : '??=' ;

// Comparison
STRICT_EQ       : '===' ;
STRICT_NEQ      : '!==' ;
EQ              : '==' ;
NEQ             : '!=' ;
LE              : '<=' ;
GE              : '>=' ;
LT              : '<' ;
GT              : '>' ;

// Arithmetic
INC             : '++' ;
DEC             : '--' ;
POW             : '**' ;
PLUS            : '+' ;
MINUS           : '-' ;
MUL             : '*' ;
DIV             : '/' ;
MOD             : '%' ;

// Logical / bitwise
AND             : '&&' ;
OR              : '||' ;
NULLISH         : '??' ;
NOT             : '!' ;
BIT_AND         : '&' ;
BIT_OR          : '|' ;
BIT_XOR         : '^' ;
BIT_NOT         : '~' ;
LSHIFT          : '<<' ;
RSHIFT          : '>>' ;
URSHIFT         : '>>>' ;

// Misc
ARROW           : '=>' ;
OPTIONAL_CHAIN  : '?.' ;
QUESTION        : '?' ;
COLON           : ':' ;
ELLIPSIS        : '...' ;

// Punctuation
LPAREN          : '(' ;
RPAREN          : ')' ;
LBRACE
    : '{' {
        if (!templateBraceDepth.isEmpty()) {
            templateBraceDepth.push(templateBraceDepth.pop() + 1);
        }
    }
    ;

RBRACE
    : '}' {
        if (!templateBraceDepth.isEmpty()) {
            int depth = templateBraceDepth.pop();

            if (depth == 0) {
                setType(TEMPLATE_EXPR_END);
                popMode();
            } else {
                templateBraceDepth.push(depth - 1);
            }
        }
    }
    ;
LBRACKET        : '[' ;
RBRACKET        : ']' ;
SEMICOLON       : ';' ;
COMMA           : ',' ;
DOT             : '.' ;

// ================= 8. Identifiers =================
IDENTIFIER : IdentStart IdentPart* ;

fragment IdentStart : [a-zA-Z_$\p{L}] ;
fragment IdentPart  : [a-zA-Z_$0-9\p{L}\p{N}] ;
// ================= 9. Comments =================

HASHBANG_COMMENT
    : {getCharIndex() == 0}? '#!'
      ~[\r\n\u2028\u2029]*
    ;

SINGLE_LINE_COMMENT
    : '//' ~[\r\n\u2028\u2029]*
      -> channel(HIDDEN)
    ;

MULTI_LINE_COMMENT
    : '/*' .*? '*/'
      -> channel(HIDDEN)
    ;

UNCLOSED_COMMENT
    : '/*' ( ~[*] | '*' ~[/] )* '*'* EOF
    ;

HTML_COMMENT
    : {getCharPositionInLine() == 0}?
      '<!--' ~[\r\n\u2028\u2029]*
    ;
// ================= 10. White space =================

LINE_TERMINATOR
    : LineTerminator
    ;

WS
    : [ \t\f]+ -> skip
    ;
// ================= 11. Invalid characters =================
ERROR_CHAR : . ;
// ================= Template mode =================
mode TEMPLATE;

TEMPLATE_END
    : '`' -> popMode
    ;

TEMPLATE_EXPR_START
    : '${' { templateBraceDepth.push(0); } -> pushMode(DEFAULT_MODE)
    ;

// Must be before TEMPLATE_TEXT.
// Detects remaining template content that reaches EOF without a closing backtick.
UNCLOSED_TEMPLATE
    : ( '\\' . | '\\' | ~[`\\] )+ EOF -> popMode
    ;

TEMPLATE_TEXT
    : ( '\\' . | ~[`\\$] | '$' {_input.LA(1) != '{'}? )+
    ;
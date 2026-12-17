lexer grammar JavaScriptLexer;
tokens { TEMPLATE_EXPR_END, UNCLOSED_TEMPLATE }
@members {
    private final java.util.Deque<Integer> templateBraceDepth =
        new java.util.ArrayDeque<>();

    private final java.util.Deque<Boolean> controlParens = new java.util.ArrayDeque<>();
    private boolean afterControl, afterProperty;
    private Token lastToken = null;

    @Override
    public void reset() {
        super.reset();
        templateBraceDepth.clear();
        controlParens.clear();
        lastToken = null;
        afterControl = afterProperty = false;
    }

    @Override
    public Token nextToken() {
        Token token = super.nextToken();

        // EOF may occur in template text or inside an interpolation.
        if (token.getType() == Token.EOF && !_modeStack.isEmpty()) {
            _modeStack.clear();
            mode(DEFAULT_MODE);
            templateBraceDepth.clear();
            CommonToken error = new CommonToken(token);
            error.setType(UNCLOSED_TEMPLATE);
            return error;
        }
        if (token != null && token.getType() != Token.EOF) {
            updateLinePosition(token.getText());

            if (token.getChannel() == Token.DEFAULT_CHANNEL) {
                int previous = lastToken == null ? Token.EOF : lastToken.getType();
                if (token.getType() == LPAREN) {
                    controlParens.push(!afterProperty && (previous == IF || previous == WHILE
                        || previous == FOR || previous == WITH || previous == SWITCH || previous == CATCH));
                }
                afterControl = token.getType() == RPAREN && !controlParens.isEmpty() && controlParens.pop();
                afterProperty = previous == DOT || previous == OPTIONAL_CHAIN;
                lastToken = token;
            }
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
            int nextIndex = i + Character.charCount(cp);

            if (cp == '\r') {
                boolean followedByLF =
                    nextIndex < text.length()
                    && text.codePointAt(nextIndex) == '\n';

                if (!followedByLF) {
                    extraLines++;
                    lastExtraTerminatorEnd = nextIndex;
                }
            } else if (cp == 0x2028 || cp == 0x2029) {
                extraLines++;
                lastExtraTerminatorEnd = nextIndex;
            } else if (cp == '\n') {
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

    // true => '/' starts a RegExp, false => division
    // UnicodeEscape guarantees the digit count and delimiters.
    private void validateIdentifierEscapes() {
        String name = getText();
        int start = name.startsWith("#") ? 1 : 0;
        for (int i = name.indexOf('\\'); i >= 0; i = name.indexOf('\\', i + 1)) {
            boolean braced = name.charAt(i + 2) == '{';
            int end = braced ? name.indexOf('}', i + 3) : i + 6;
            int cp = 0;
            for (int j = i + (braced ? 3 : 2); j < end; j++) {
                cp = cp * 16 + Character.digit(name.charAt(j), 16);
                if (cp > Character.MAX_CODE_POINT) {
                    setType(ERROR_CHAR);
                    return;
                }
            }
            if (cp == '$' || cp == '_' || Character.isUnicodeIdentifierStart(cp)) continue;
            if (i > start && (cp == 0x200C || cp == 0x200D ||
                    (Character.isUnicodeIdentifierPart(cp) && !Character.isIdentifierIgnorable(cp)))) continue;
            setType(ERROR_CHAR);
            return;
        }
    }

    private boolean isRegexPossible() {
        if (lastToken == null) {
            return true;
        }

        if (afterControl) return true;
        if (afterProperty) return false;
        switch (lastToken.getType()) {
            case IDENTIFIER:
            case PRIVATE_IDENTIFIER:
            case INTEGER:
            case FLOAT:
            case HEX_NUMBER:
            case OCTAL_NUMBER:
            case BINARY_NUMBER:
            case BIGINT:
            case STRING:
            case REGEX:
            case TEMPLATE_END:
            case BOOLEAN_LITERAL:
            case NULL_LITERAL:
            case THIS:
            case SUPER:
            case RPAREN:
            case RBRACKET:
            case RBRACE:
            case INC:
            case DEC:
                return false;

            default:
                return true;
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
OF         : 'of';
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

// strings: stop at an unescaped line terminator or EOF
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
    : ~["\\\r\n\u2028\u2029]
    | '\\' LineTerminator
    | '\\' ~[\r\n\u2028\u2029]
    ;

// Characters allowed inside single-quoted strings
fragment SQChar
    : ~['\\\r\n\u2028\u2029]
    | '\\' LineTerminator
    | '\\' ~[\r\n\u2028\u2029]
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

TEMPLATE_START
    : '`' -> pushMode(TEMPLATE)
    ;
 REGEX : {isRegexPossible()}? '/' RegexFirstChar RegexChar* '/' [a-zA-Z]* ;

 fragment RegexFirstChar : ~[\r\n\u2028\u2029\\/*[] | '\\' ~[\r\n\u2028\u2029] | RegexClass ;
 fragment RegexChar      : ~[\r\n\u2028\u2029\\/[]  | '\\' ~[\r\n\u2028\u2029] | RegexClass ;
 fragment RegexClass     : '[' ( ~[\r\n\u2028\u2029\]\\] | '\\' ~[\r\n\u2028\u2029] )* ']' ;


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
OPTIONAL_CHAIN  : '?.' {_input.LA(1) < '0' || _input.LA(1) > '9'}? ;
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
PRIVATE_IDENTIFIER
    : '#' IdentStart IdentPart* { validateIdentifierEscapes(); }
    ;

IDENTIFIER
    : IdentStart IdentPart* { validateIdentifierEscapes(); }
    ;

fragment IdentStart
    : [_$\p{ID_Start}] | UnicodeEscape
    ;

fragment IdentPart
    : [$\p{ID_Continue}\u200C\u200D] | UnicodeEscape
    ;

fragment UnicodeEscape
    : '\\u' HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT
    | '\\u{' HEX_DIGIT+ '}'
    ;

// ================= 9. Comments =================

HASHBANG_COMMENT
    : {getCharIndex() == 0}? '#!'
      ~[\r\n\u2028\u2029]*
      -> channel(HIDDEN)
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
      -> channel(HIDDEN)
    ;
// ================= 10. White space =================

LINE_TERMINATOR
    : LineTerminator -> channel(HIDDEN)
    ;

WS
    : [\p{Zs}\t\f\u000B\uFEFF]+ -> skip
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

TEMPLATE_TEXT
    : ( '\\' . | ~[`\\$] | '$' {_input.LA(1) != '{'}? )+
    ;
// Keep a trailing backslash in the unfinished template until EOF.
TEMPLATE_TRAILING_ESCAPE : '\\' EOF -> type(TEMPLATE_TEXT) ;

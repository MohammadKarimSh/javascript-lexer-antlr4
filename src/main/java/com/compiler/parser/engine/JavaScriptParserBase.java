package com.compiler.parser.engine;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;

/**
 * Base class of the generated JavaScriptParser (options.superClass in the grammar).
 * Holds the predicates for ASI and for contextual keywords
 * (async / of / from / as / get / set / static), so the Lexer stays untouched.
 *
 * ASI is decided from token LINE NUMBERS: "is there a line break between the
 * previous token and the next one?" = next token's line > line where the
 * previous token ends. This also covers newlines inside skipped whitespace
 * and comments, so WS can stay "-> skip".
 */
public abstract class JavaScriptParserBase extends Parser {

    public JavaScriptParserBase(TokenStream input) {
        super(input);
    }

    /** True when the next token text equals {@code text} (contextual keywords). */
    protected boolean here(String text) {
        Token next = _input.LT(1);
        return next != null && next.getType() != Token.EOF && text.equals(next.getText());
    }

    /**
     * True when the next tokens start an async function or async arrow:
     *   async function ...      async x => ...      async (a, b) => ...
     */
    protected boolean asyncAhead() {
        Token first = _input.LT(1);
        if (first == null || first.getType() == Token.EOF || !"async".equals(first.getText())) {
            return false;
        }
        Token second = _input.LT(2);
        if (second == null || second.getType() == Token.EOF || second.getLine() > endLine(first)) {
            return false; // "async [no LineTerminator here] ..."
        }
        String t = second.getText();
        if ("function".equals(t)) {
            return true;
        }
        if ("(".equals(t)) {                       // async (a, b) => ...
            int depth = 0;
            for (int k = 2; ; k++) {
                Token tok = _input.LT(k);
                if (tok == null || tok.getType() == Token.EOF) {
                    return false;
                }
                String x = tok.getText();
                if (x.length() == 1) {
                    if (x.equals("(")) depth++;
                    else if (x.equals(")") && --depth == 0) {
                        Token after = _input.LT(k + 1);
                        return after != null && "=>".equals(after.getText());
                    }
                }
            }
        }
        Token third = _input.LT(3);                // async x => ...
        return third != null && "=>".equals(third.getText()) && !"=>".equals(t);
    }

    /** True when the next token is '}'. */
    protected boolean closeBrace() {
        Token next = _input.LT(1);
        return next != null && next.getType() != Token.EOF && "}".equals(next.getText());
    }

    /** True when a line terminator separates the previous token from the next one. */
    protected boolean lineTerminatorAhead() {
        Token prev = _input.LT(-1);
        Token next = _input.LT(1);
        if (prev == null || next == null || next.getType() == Token.EOF) {
            return false;
        }
        return next.getLine() > endLine(prev);
    }

    /** Line on which the token ends (strings / templates / comments can span lines). */
    private static int endLine(Token token) {
        int line = token.getLine();
        String text = token.getText();
        if (text == null) {
            return line;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                line++;
            } else if (c == '\r' && (i + 1 >= text.length() || text.charAt(i + 1) != '\n')) {
                line++; // lone CR
            }
        }
        return line;
    }
}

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
    // ================= Function Context Validation =================

    private static final class FunctionContextState {
        final boolean awaitAllowed;
        final boolean yieldAllowed;

        FunctionContextState(boolean awaitAllowed, boolean yieldAllowed) {
            this.awaitAllowed = awaitAllowed;
            this.yieldAllowed = yieldAllowed;
        }
    }

    private final java.util.Deque<FunctionContextState> functionContextStack =
            new java.util.ArrayDeque<>();

    private boolean awaitAllowedInCurrentFunction = false;
    private boolean yieldAllowedInCurrentFunction = false;

    protected void enterFunctionContext(boolean async, boolean generator) {
        functionContextStack.push(
                new FunctionContextState(
                        awaitAllowedInCurrentFunction,
                        yieldAllowedInCurrentFunction
                )
        );

        awaitAllowedInCurrentFunction = async;
        yieldAllowedInCurrentFunction = generator;
    }

    protected void exitFunctionContext() {
        if (functionContextStack.isEmpty()) {
            return;
        }

        FunctionContextState previous = functionContextStack.pop();

        awaitAllowedInCurrentFunction = previous.awaitAllowed;
        yieldAllowedInCurrentFunction = previous.yieldAllowed;
    }

    protected boolean awaitAllowed() {
        return awaitAllowedInCurrentFunction;
    }

    protected boolean yieldAllowed() {
        return yieldAllowedInCurrentFunction;
    }
    private static boolean isLineTerminatorToken(Token token) {
        if (token == null || token.getText() == null) {
            return false;
        }

        String text = token.getText();

        return "\r".equals(text)
                || "\n".equals(text)
                || "\r\n".equals(text)
                || (text.length() == 1
                && (text.charAt(0) == 0x2028
                || text.charAt(0) == 0x2029));
    }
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

        if (first == null ||
                first.getType() == Token.EOF ||
                !"async".equals(first.getText())) {
            return false;
        }

        Token second = _input.LT(2);

        // No LineTerminator between async and the next token
        if (second == null ||
                second.getType() == Token.EOF ||
                isLineTerminatorToken(second) ||
                second.getLine() > endLine(first)) {
            return false;
        }
        String t = second.getText();

        if ("function".equals(t)) {
            return true;
        }

        // async (a, b) => ...
        if ("(".equals(t)) {
            int depth = 0;

            for (int k = 2; ; k++) {
                Token tok = _input.LT(k);

                if (tok == null || tok.getType() == Token.EOF) {
                    return false;
                }

                String x = tok.getText();

                if ("(".equals(x)) {
                    depth++;
                } else if (")".equals(x)) {
                    depth--;

                    if (depth == 0) {
                        Token after = _input.LT(k + 1);

                        return after != null
                                && after.getType() != Token.EOF
                                && "=>".equals(after.getText())
                                && after.getLine() <= endLine(tok);
                    }
                }
            }
        }

        // async x => ...
        Token third = _input.LT(3);

        return third != null
                && third.getType() != Token.EOF
                && "=>".equals(third.getText())
                && third.getLine() <= endLine(second);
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

        if (next == null || next.getType() == Token.EOF) {
            return false;
        }

        // Explicit line terminator token
        if (isLineTerminatorToken(next)) {
            return true;
        }

        // Fallback: line breaks inside hidden comments
        if (prev == null) {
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
            } else if (c == '\r' &&
                    (i + 1 >= text.length() || text.charAt(i + 1) != '\n')) {
                line++;
            } else if (c == 0x2028 || c == 0x2029) {
                line++;
            }
        }
        return line;
    }
}

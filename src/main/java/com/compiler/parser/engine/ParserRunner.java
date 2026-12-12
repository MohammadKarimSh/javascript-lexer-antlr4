package com.compiler.parser.engine;

import com.compiler.lexer.engine.LexerRunner;
import com.compiler.lexer.errors.LexicalErrorListener;
import com.compiler.lexer.errors.TokenErrorChecker;
import com.compiler.parser.errors.ParseErrorListener;
import com.compiler.parser.generated.JavaScriptParser;

import org.antlr.v4.runtime.CommonTokenStream;

/**
 * Lexer -> Parser pipeline. Mirrors LexerRunner.analyze(...):
 *
 *   1. LexerRunner.analyze      : source  -> tokens
 *   2. TokenErrorChecker.check  : error tokens -> readable lexical errors
 *   3. JavaScriptParser.program : tokens  -> parse tree  (skipped if step 2 found errors)
 *
 * Parsing is skipped on lexical errors because INVALID_NUMBER / UNCLOSED_* / ERROR_CHAR
 * tokens would only produce a cascade of misleading syntax errors.
 */
public class ParserRunner {

    /** Outcome of one run. {@code tree} is null when parsing was skipped. */
    public static class Result {
        public final JavaScriptParser parser;
        public final JavaScriptParser.ProgramContext tree;

        Result(JavaScriptParser parser, JavaScriptParser.ProgramContext tree) {
            this.parser = parser;
            this.tree = tree;
        }

        public boolean parsed() { return tree != null; }
    }

    public static Result analyze(String source,
                                 LexicalErrorListener lexErrors,
                                 ParseErrorListener parseErrors) {
        CommonTokenStream tokens = LexerRunner.analyze(source, lexErrors);
        TokenErrorChecker.check(tokens, lexErrors);

        if (lexErrors.hasErrors()) {
            return new Result(null, null);
        }

        JavaScriptParser parser = new JavaScriptParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(parseErrors);

        JavaScriptParser.ProgramContext tree = parser.program();
        return new Result(parser, tree);
    }
}

package com.compiler.parser;

import com.compiler.lexer.errors.LexicalErrorListener;
import com.compiler.parser.engine.ParserRunner;
import com.compiler.parser.errors.ParseErrorListener;
import com.compiler.parser.output.TreePrinter;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Usage: Main [file.js | -] [--full] [--lisp] [--quiet]
 *   --full   do not fold pass-through rule chains in the printed tree
 *   --lisp   print the tree in LISP form
 *   --quiet  print only errors and the verdict line
 *   "-"      read the source from stdin
 *
 * Exit code: 0 = OK, 1 = lexical/syntax errors, 2 = cannot read the file.
 */
public class Main {

    private static final String DEFAULT_FILE = "examples/parser/sample.js";

    public static void main(String[] args) {
        String file = DEFAULT_FILE;
        boolean full = false, lisp = false, quiet = false;
        for (String arg : args) {
            switch (arg) {
                case "--full":  full = true;  break;
                case "--lisp":  lisp = true;  break;
                case "--quiet": quiet = true; break;
                default:        file = arg;
            }
        }

        String source;
        try {
            if (file.equals("-")) {
                source = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
            } else {
                Path path = Paths.get(file);
                source = Files.readString(path, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("Cannot read file: " + file);
            System.err.println("Reason: " + e.getMessage());
            System.exit(2);
            return;
        }

        LexicalErrorListener lexErrors = new LexicalErrorListener();
        ParseErrorListener parseErrors = new ParseErrorListener();
        ParserRunner.Result result = ParserRunner.analyze(source, lexErrors, parseErrors);

        if (lexErrors.hasErrors()) {
            lexErrors.printErrors();
            System.out.println("FAILED: lexical errors, parsing skipped");
            System.exit(1);
        }

        if (!quiet) {
            // Box-drawing characters: force UTF-8 whatever the platform default is.
            PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
            out.print(lisp
                    ? result.tree.toStringTree(result.parser) + "\n"
                    : TreePrinter.print(result.tree, result.parser, !full));
            out.flush();
        }

        if (parseErrors.hasErrors()) {
            parseErrors.printErrors();
            System.out.println("FAILED: " + parseErrors.getErrors().size() + " syntax error(s)");
            System.exit(1);
        }
        System.out.println("OK: parsed without errors");
    }
}

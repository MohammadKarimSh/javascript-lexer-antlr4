package com.compiler.parser;

import com.compiler.lexer.errors.LexicalErrorListener;
import com.compiler.parser.engine.ParserRunner;
import com.compiler.parser.errors.ParseErrorListener;
import com.compiler.parser.output.TreePrinter;
import com.compiler.ast.ASTBuilder;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Usage: Main [file.js | -] [--parse-tree | --full] [--lisp] [--quiet]
 *   --full   do not fold pass-through rule chains in the printed tree
 *   --lisp   print the tree in LISP form
 *   --quiet  print only errors and the verdict line
 *   --error-trees  print each negative test tree with ANTLR error nodes
 *   --negative-tests=N  check each nonblank line from N as a separate invalid example
 *   "-"      read the source from stdin
 *
 * Exit code: 0 = OK, 1 = lexical/syntax errors, 2 = cannot read the file.
 */
public class Main {

    private static final String DEFAULT_FILE = "examples/parser/sample.js";

    public static void main(String[] args) {
        String file = DEFAULT_FILE;
        boolean parseTree = false;
        boolean full = false, lisp = false, quiet = false, errorTrees = false;
        int firstTest = 0;
        for (String arg : args) {
            if (arg.startsWith("--negative-tests=")) {
                try {
                    firstTest = Integer.parseInt(arg.substring("--negative-tests=".length()));
                    if (firstTest < 1) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    System.err.println("Expected --negative-tests=<positive line number>");
                    System.exit(2);
                }
                continue;
            }
            switch (arg) {
                case "--error-trees": errorTrees = true; break;
                case "--parse-tree": parseTree = true; break;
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

        if (firstTest > 0) {
            System.exit(checkNegativeTests(source, firstTest, errorTrees && !quiet, full));
        }

        LexicalErrorListener lexErrors = new LexicalErrorListener();
        ParseErrorListener parseErrors = new ParseErrorListener();
        ParserRunner.Result result = ParserRunner.analyze(source, lexErrors, parseErrors);

        if (lexErrors.hasErrors()) {
            lexErrors.printErrors();
            System.out.println("FAILED: lexical errors, parsing skipped");
            System.exit(1);
        }

        if (!quiet && (parseTree || full || lisp)) {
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
        if (!quiet && !parseTree && !full && !lisp) {
            System.out.print(new ASTBuilder().visit(result.tree).prettyPrint(""));
        }
        System.out.println("OK: parsed without errors");
    }

    private static int checkNegativeTests(String source, int firstLine, boolean trees, boolean full) {
        String[] lines = source.split("\\R");
        int total = 0, rejected = 0;
        for (int i = firstLine - 1; i < lines.length; i++) {
            // The test sheet may have each invalid example commented out.
            String code = lines[i].replaceFirst("^(\\s*)//", "$1  ");
            if (code.isBlank()) continue;
            total++;
            LexicalErrorListener lex = new LexicalErrorListener();
            ParseErrorListener syntax = new ParseErrorListener();
            ParserRunner.Result parsed = ParserRunner.analyze(code, lex, syntax);
            String result;
            if (lex.hasErrors()) {
                result = "LEXICAL ERROR";
            } else if (syntax.hasErrors()) {
                rejected++;
                String error = syntax.getErrors().get(0);
                result = error.replaceFirst("^Error at 1:", "Syntax error at " + (i + 1) + ":")
                              .replaceFirst(" expecting [{].*", "");
            } else {
                result = "ACCEPTED (expected syntax error)";
            }
            System.out.printf("Line %d | %s | %s%n", i + 1, code.strip().split("\\s+//", 2)[0], result);
            if (trees && parsed.parsed()) {
                System.out.println(TreePrinter.print(parsed.tree, parsed.parser, !full));
            }
        }
        if (total == 0) {
            System.err.println("No test cases found");
            return 2;
        }
        System.out.printf("%d cases, %d syntax errors, %d failed%n", total, rejected, total - rejected);
        return rejected == total ? 0 : 1;
    }
}

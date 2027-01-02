package com.compiler.parser.output;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

/**
 * Pretty-prints a parse tree. In compact mode (default) pass-through chains
 * are folded onto one line, e.g.
 *   singleExpression > PrimaryExpr > primaryExpression > literal : INTEGER '1'
 */
public final class TreePrinter {

    private final Parser parser;
    private final Vocabulary vocabulary;
    private final boolean compact;
    private final StringBuilder out = new StringBuilder();

    private TreePrinter(Parser parser, boolean compact) {
        this.parser = parser;
        this.vocabulary = parser.getVocabulary();
        this.compact = compact;
    }

    public static String print(ParseTree root, Parser parser) {
        return print(root, parser, true);
    }

    public static String print(ParseTree root, Parser parser, boolean compact) {
        TreePrinter printer = new TreePrinter(parser, compact);
        printer.node(root, "", true, true);
        return printer.out.toString();
    }

    private void node(ParseTree node, String prefix, boolean last, boolean root) {
        String branch = root ? "" : (last ? "└── " : "├── ");
        String childPrefix = root ? "" : prefix + (last ? "    " : "│   ");

        if (node instanceof TerminalNode) {
            out.append(prefix).append(branch).append(terminal((TerminalNode) node)).append('\n');
            return;
        }

        // Fold pass-through chains: rule with exactly one child that is a rule.
        StringBuilder label = new StringBuilder(ruleLabel((ParserRuleContext) node));
        ParseTree current = node;
        if (compact) {
            while (current.getChildCount() == 1 && current.getChild(0) instanceof ParserRuleContext) {
                current = current.getChild(0);
                label.append(" > ").append(ruleLabel((ParserRuleContext) current));
            }
            // Chain that ends in a single token: print it on the same line.
            if (current.getChildCount() == 1 && current.getChild(0) instanceof TerminalNode) {
                out.append(prefix).append(branch).append(label).append(" : ")
                   .append(terminal((TerminalNode) current.getChild(0))).append('\n');
                return;
            }
        }

        out.append(prefix).append(branch).append(label).append('\n');
        int n = current.getChildCount();
        for (int i = 0; i < n; i++) {
            node(current.getChild(i), childPrefix, i == n - 1, false);
        }
    }

    /** Rule name, or the alternative label (e.g. AdditiveExpression) when the rule has labels. */
    private String ruleLabel(ParserRuleContext ctx) {
        String rule = parser.getRuleNames()[ctx.getRuleIndex()];
        String cls = ctx.getClass().getSimpleName();
        if (cls.endsWith("Context")) {
            cls = cls.substring(0, cls.length() - "Context".length());
        }
        if (cls.equalsIgnoreCase("Build" + rule)) return rule;
        boolean labelled = !cls.equalsIgnoreCase(rule);
        return labelled ? cls : rule;
    }

    private String terminal(TerminalNode node) {
        Token token = node.getSymbol();
        String text = token.getText();
        if (node instanceof ErrorNode) {
            return "<error: '" + escape(text) + "'>";
        }
        if (token.getType() == Token.EOF) {
            return "EOF";
        }
        String name = vocabulary.getSymbolicName(token.getType());
        if (name == null) {
            name = vocabulary.getDisplayName(token.getType());
        }
        return name + " '" + escape(text) + "'";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}

import com.compiler.lexer.generated.JavaScriptLexer;
import com.compiler.parser.generated.JavaScriptParser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import java.nio.file.Paths;

public class ExprRunner {
    public static void main(String[] args) throws Exception {
        boolean tokensOnly = args[0].equals("-t");
        CharStream cs = (args[0].equals("-e") || tokensOnly)
                ? CharStreams.fromString(args[1])
                : CharStreams.fromPath(Paths.get(args[0]));

        JavaScriptLexer lexer = new JavaScriptLexer(cs);
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        if (tokensOnly) {
            tokens.fill();
            for (Token t : tokens.getTokens()) {
                if (t.getType() == Token.EOF) break;
                System.out.println(JavaScriptLexer.VOCABULARY.getSymbolicName(t.getType())
                        + "  '" + t.getText() + "'");
            }
            return;
        }

        JavaScriptParser parser = new JavaScriptParser(tokens);
        ParseTree tree = parser.program();
        System.out.println(tree.toStringTree(parser));
        System.out.println("syntax errors: " + parser.getNumberOfSyntaxErrors());
    }
}
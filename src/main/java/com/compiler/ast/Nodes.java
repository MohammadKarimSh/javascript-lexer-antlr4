package com.compiler.ast;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Concrete AST types. Lists preserve source order and null array slots. */
public final class Nodes {
    private Nodes() {}

    public static final class Program extends ASTNode {
        public final List<ASTNode> body;

        public Program(List<ASTNode> body) {
            this.body = Collections.unmodifiableList(new ArrayList<>(body));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "body", body);
        }
    }

    public static final class Identifier extends ASTNode {
        public final String name;

        public Identifier(String name) {
            this.name = name;
        }

        @Override public String prettyPrint(String indent) {
            return indent + "Identifier [" + name + "]\n";
        }
    }

    public static final class Literal extends ASTNode {
        public final String value;

        public Literal(String value) {
            this.value = value;
        }

        @Override public String prettyPrint(String indent) {
            return indent + "Literal [" + value + "]\n";
        }
    }

    public static final class PrivateIdentifier extends ASTNode {
        public final String name;

        public PrivateIdentifier(String name) {
            this.name = name;
        }

        @Override public String prettyPrint(String indent) {
            return indent + "PrivateIdentifier [" + name + "]\n";
        }
    }

    public static final class TemplateElement extends ASTNode {
        public final String value;

        public TemplateElement(String value) {
            this.value = value;
        }

        @Override public String prettyPrint(String indent) {
            return indent + "TemplateElement [" + value + "]\n";
        }
    }

    public static final class VariableDeclaration extends ASTNode {
        public final String kind;
        public final List<ASTNode> declarations;

        public VariableDeclaration(String kind, List<ASTNode> declarations) {
            this.kind = kind;
            this.declarations = Collections.unmodifiableList(new ArrayList<>(declarations));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "kind", kind, "declarations", declarations);
        }
    }

    public static final class VariableDeclarator extends ASTNode {
        public final ASTNode id;
        public final ASTNode init;

        public VariableDeclarator(ASTNode id, ASTNode init) {
            this.id = id;
            this.init = init;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "id", id, "init", init);
        }
    }

    public static final class FunctionDeclaration extends ASTNode {
        public final ASTNode id;
        public final List<ASTNode> params;
        public final ASTNode body;
        public final boolean async;
        public final boolean generator;

        public FunctionDeclaration(ASTNode id, List<ASTNode> params, ASTNode body, boolean async, boolean generator) {
            this.id = id;
            this.params = Collections.unmodifiableList(new ArrayList<>(params));
            this.body = body;
            this.async = async;
            this.generator = generator;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "id", id, "params", params, "body", body, "async", async, "generator", generator);
        }
    }

    public static final class FunctionExpression extends ASTNode {
        public final ASTNode id;
        public final List<ASTNode> params;
        public final ASTNode body;
        public final boolean async;
        public final boolean generator;

        public FunctionExpression(ASTNode id, List<ASTNode> params, ASTNode body, boolean async, boolean generator) {
            this.id = id;
            this.params = Collections.unmodifiableList(new ArrayList<>(params));
            this.body = body;
            this.async = async;
            this.generator = generator;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "id", id, "params", params, "body", body, "async", async, "generator", generator);
        }
    }

    public static final class ArrowFunctionExpression extends ASTNode {
        public final List<ASTNode> params;
        public final ASTNode body;
        public final boolean async;

        public ArrowFunctionExpression(List<ASTNode> params, ASTNode body, boolean async) {
            this.params = Collections.unmodifiableList(new ArrayList<>(params));
            this.body = body;
            this.async = async;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "params", params, "body", body, "async", async);
        }
    }

    public static final class BlockStatement extends ASTNode {
        public final List<ASTNode> body;

        public BlockStatement(List<ASTNode> body) {
            this.body = Collections.unmodifiableList(new ArrayList<>(body));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "body", body);
        }
    }

    public static final class ReturnStatement extends ASTNode {
        public final ASTNode argument;

        public ReturnStatement(ASTNode argument) {
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument);
        }
    }

    public static final class ExpressionStatement extends ASTNode {
        public final ASTNode expression;

        public ExpressionStatement(ASTNode expression) {
            this.expression = expression;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "expression", expression);
        }
    }

    public static final class IfStatement extends ASTNode {
        public final ASTNode test;
        public final ASTNode consequent;
        public final ASTNode alternate;

        public IfStatement(ASTNode test, ASTNode consequent, ASTNode alternate) {
            this.test = test;
            this.consequent = consequent;
            this.alternate = alternate;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "test", test, "consequent", consequent, "alternate", alternate);
        }
    }

    public static final class WhileStatement extends ASTNode {
        public final ASTNode test;
        public final ASTNode body;

        public WhileStatement(ASTNode test, ASTNode body) {
            this.test = test;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "test", test, "body", body);
        }
    }

    public static final class DoWhileStatement extends ASTNode {
        public final ASTNode test;
        public final ASTNode body;

        public DoWhileStatement(ASTNode test, ASTNode body) {
            this.test = test;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "test", test, "body", body);
        }
    }

    public static final class ForStatement extends ASTNode {
        public final ASTNode init;
        public final ASTNode test;
        public final ASTNode update;
        public final ASTNode body;

        public ForStatement(ASTNode init, ASTNode test, ASTNode update, ASTNode body) {
            this.init = init;
            this.test = test;
            this.update = update;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "init", init, "test", test, "update", update, "body", body);
        }
    }

    public static final class ForInStatement extends ASTNode {
        public final ASTNode left;
        public final ASTNode right;
        public final ASTNode body;

        public ForInStatement(ASTNode left, ASTNode right, ASTNode body) {
            this.left = left;
            this.right = right;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "left", left, "right", right, "body", body);
        }
    }

    public static final class ForOfStatement extends ASTNode {
        public final ASTNode left;
        public final ASTNode right;
        public final ASTNode body;
        public final boolean await;

        public ForOfStatement(ASTNode left, ASTNode right, ASTNode body, boolean await) {
            this.left = left;
            this.right = right;
            this.body = body;
            this.await = await;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "left", left, "right", right, "body", body, "await", await);
        }
    }

    public static final class BinaryExpression extends ASTNode {
        public final String operator;
        public final ASTNode left;
        public final ASTNode right;

        public BinaryExpression(String operator, ASTNode left, ASTNode right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "operator", operator, "left", left, "right", right);
        }
    }

    public static final class LogicalExpression extends ASTNode {
        public final String operator;
        public final ASTNode left;
        public final ASTNode right;

        public LogicalExpression(String operator, ASTNode left, ASTNode right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "operator", operator, "left", left, "right", right);
        }
    }

    public static final class UnaryExpression extends ASTNode {
        public final String operator;
        public final ASTNode argument;

        public UnaryExpression(String operator, ASTNode argument) {
            this.operator = operator;
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "operator", operator, "argument", argument);
        }
    }

    public static final class UpdateExpression extends ASTNode {
        public final String operator;
        public final ASTNode argument;
        public final boolean prefix;

        public UpdateExpression(String operator, ASTNode argument, boolean prefix) {
            this.operator = operator;
            this.argument = argument;
            this.prefix = prefix;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "operator", operator, "argument", argument, "prefix", prefix);
        }
    }

    public static final class AssignmentExpression extends ASTNode {
        public final String operator;
        public final ASTNode left;
        public final ASTNode right;

        public AssignmentExpression(String operator, ASTNode left, ASTNode right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "operator", operator, "left", left, "right", right);
        }
    }

    public static final class CallExpression extends ASTNode {
        public final ASTNode callee;
        public final List<ASTNode> arguments;
        public final boolean optional;

        public CallExpression(ASTNode callee, List<ASTNode> arguments, boolean optional) {
            this.callee = callee;
            this.arguments = Collections.unmodifiableList(new ArrayList<>(arguments));
            this.optional = optional;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "callee", callee, "arguments", arguments, "optional", optional);
        }
    }

    public static final class MemberExpression extends ASTNode {
        public final ASTNode object;
        public final ASTNode property;
        public final boolean computed;
        public final boolean optional;

        public MemberExpression(ASTNode object, ASTNode property, boolean computed, boolean optional) {
            this.object = object;
            this.property = property;
            this.computed = computed;
            this.optional = optional;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "object", object, "property", property, "computed", computed, "optional", optional);
        }
    }

    public static final class ArrayExpression extends ASTNode {
        public final List<ASTNode> elements;

        public ArrayExpression(List<ASTNode> elements) {
            this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "elements", elements);
        }
    }

    public static final class AwaitExpression extends ASTNode {
        public final ASTNode argument;

        public AwaitExpression(ASTNode argument) {
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument);
        }
    }

    public static final class ConditionalExpression extends ASTNode {
        public final ASTNode test;
        public final ASTNode consequent;
        public final ASTNode alternate;

        public ConditionalExpression(ASTNode test, ASTNode consequent, ASTNode alternate) {
            this.test = test;
            this.consequent = consequent;
            this.alternate = alternate;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "test", test, "consequent", consequent, "alternate", alternate);
        }
    }

    public static final class SequenceExpression extends ASTNode {
        public final List<ASTNode> expressions;

        public SequenceExpression(List<ASTNode> expressions) {
            this.expressions = Collections.unmodifiableList(new ArrayList<>(expressions));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "expressions", expressions);
        }
    }

    public static final class NewExpression extends ASTNode {
        public final ASTNode callee;
        public final List<ASTNode> arguments;

        public NewExpression(ASTNode callee, List<ASTNode> arguments) {
            this.callee = callee;
            this.arguments = Collections.unmodifiableList(new ArrayList<>(arguments));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "callee", callee, "arguments", arguments);
        }
    }

    public static final class SpreadElement extends ASTNode {
        public final ASTNode argument;

        public SpreadElement(ASTNode argument) {
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument);
        }
    }

    public static final class RestElement extends ASTNode {
        public final ASTNode argument;

        public RestElement(ASTNode argument) {
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument);
        }
    }

    public static final class AssignmentPattern extends ASTNode {
        public final ASTNode left;
        public final ASTNode right;

        public AssignmentPattern(ASTNode left, ASTNode right) {
            this.left = left;
            this.right = right;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "left", left, "right", right);
        }
    }

    public static final class ObjectExpression extends ASTNode {
        public final List<ASTNode> properties;

        public ObjectExpression(List<ASTNode> properties) {
            this.properties = Collections.unmodifiableList(new ArrayList<>(properties));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "properties", properties);
        }
    }

    public static final class ObjectPattern extends ASTNode {
        public final List<ASTNode> properties;

        public ObjectPattern(List<ASTNode> properties) {
            this.properties = Collections.unmodifiableList(new ArrayList<>(properties));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "properties", properties);
        }
    }

    public static final class ArrayPattern extends ASTNode {
        public final List<ASTNode> elements;

        public ArrayPattern(List<ASTNode> elements) {
            this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "elements", elements);
        }
    }

    public static final class Property extends ASTNode {
        public final ASTNode key;
        public final ASTNode value;
        public final String kind;
        public final boolean computed;
        public final boolean shorthand;

        public Property(ASTNode key, ASTNode value, String kind, boolean computed, boolean shorthand) {
            this.key = key;
            this.value = value;
            this.kind = kind;
            this.computed = computed;
            this.shorthand = shorthand;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "key", key, "value", value, "kind", kind, "computed", computed, "shorthand", shorthand);
        }
    }

    public static final class TemplateLiteral extends ASTNode {
        public final List<ASTNode> parts;

        public TemplateLiteral(List<ASTNode> parts) {
            this.parts = Collections.unmodifiableList(new ArrayList<>(parts));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "parts", parts);
        }
    }

    public static final class ThisExpression extends ASTNode {

        @Override public String prettyPrint(String indent) {
            return render(indent);
        }
    }

    public static final class Super extends ASTNode {

        @Override public String prettyPrint(String indent) {
            return render(indent);
        }
    }

    public static final class YieldExpression extends ASTNode {
        public final ASTNode argument;
        public final boolean delegate;

        public YieldExpression(ASTNode argument, boolean delegate) {
            this.argument = argument;
            this.delegate = delegate;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument, "delegate", delegate);
        }
    }

    public static final class SwitchStatement extends ASTNode {
        public final ASTNode discriminant;
        public final List<ASTNode> cases;

        public SwitchStatement(ASTNode discriminant, List<ASTNode> cases) {
            this.discriminant = discriminant;
            this.cases = Collections.unmodifiableList(new ArrayList<>(cases));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "discriminant", discriminant, "cases", cases);
        }
    }

    public static final class SwitchCase extends ASTNode {
        public final ASTNode test;
        public final List<ASTNode> consequent;

        public SwitchCase(ASTNode test, List<ASTNode> consequent) {
            this.test = test;
            this.consequent = Collections.unmodifiableList(new ArrayList<>(consequent));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "test", test, "consequent", consequent);
        }
    }

    public static final class LabeledStatement extends ASTNode {
        public final ASTNode label;
        public final ASTNode body;

        public LabeledStatement(ASTNode label, ASTNode body) {
            this.label = label;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "label", label, "body", body);
        }
    }

    public static final class TryStatement extends ASTNode {
        public final ASTNode block;
        public final ASTNode handler;
        public final ASTNode finalizer;

        public TryStatement(ASTNode block, ASTNode handler, ASTNode finalizer) {
            this.block = block;
            this.handler = handler;
            this.finalizer = finalizer;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "block", block, "handler", handler, "finalizer", finalizer);
        }
    }

    public static final class CatchClause extends ASTNode {
        public final ASTNode param;
        public final ASTNode body;

        public CatchClause(ASTNode param, ASTNode body) {
            this.param = param;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "param", param, "body", body);
        }
    }

    public static final class BreakStatement extends ASTNode {
        public final ASTNode label;

        public BreakStatement(ASTNode label) {
            this.label = label;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "label", label);
        }
    }

    public static final class ContinueStatement extends ASTNode {
        public final ASTNode label;

        public ContinueStatement(ASTNode label) {
            this.label = label;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "label", label);
        }
    }

    public static final class ThrowStatement extends ASTNode {
        public final ASTNode argument;

        public ThrowStatement(ASTNode argument) {
            this.argument = argument;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "argument", argument);
        }
    }

    public static final class DebuggerStatement extends ASTNode {

        @Override public String prettyPrint(String indent) {
            return render(indent);
        }
    }

    public static final class EmptyStatement extends ASTNode {

        @Override public String prettyPrint(String indent) {
            return render(indent);
        }
    }

    public static final class ClassDeclaration extends ASTNode {
        public final ASTNode id;
        public final ASTNode superClass;
        public final ASTNode body;

        public ClassDeclaration(ASTNode id, ASTNode superClass, ASTNode body) {
            this.id = id;
            this.superClass = superClass;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "id", id, "superClass", superClass, "body", body);
        }
    }

    public static final class ClassExpression extends ASTNode {
        public final ASTNode id;
        public final ASTNode superClass;
        public final ASTNode body;

        public ClassExpression(ASTNode id, ASTNode superClass, ASTNode body) {
            this.id = id;
            this.superClass = superClass;
            this.body = body;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "id", id, "superClass", superClass, "body", body);
        }
    }

    public static final class ClassBody extends ASTNode {
        public final List<ASTNode> body;

        public ClassBody(List<ASTNode> body) {
            this.body = Collections.unmodifiableList(new ArrayList<>(body));
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "body", body);
        }
    }

    public static final class MethodDefinition extends ASTNode {
        public final ASTNode key;
        public final ASTNode value;
        public final String kind;
        public final boolean computed;
        public final boolean isStatic;

        public MethodDefinition(ASTNode key, ASTNode value, String kind, boolean computed, boolean isStatic) {
            this.key = key;
            this.value = value;
            this.kind = kind;
            this.computed = computed;
            this.isStatic = isStatic;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "key", key, "value", value, "kind", kind, "computed", computed, "static", isStatic);
        }
    }

    public static final class PropertyDefinition extends ASTNode {
        public final ASTNode key;
        public final ASTNode value;
        public final boolean computed;
        public final boolean isStatic;

        public PropertyDefinition(ASTNode key, ASTNode value, boolean computed, boolean isStatic) {
            this.key = key;
            this.value = value;
            this.computed = computed;
            this.isStatic = isStatic;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "key", key, "value", value, "computed", computed, "static", isStatic);
        }
    }

    public static final class ImportDeclaration extends ASTNode {
        public final List<ASTNode> specifiers;
        public final ASTNode source;

        public ImportDeclaration(List<ASTNode> specifiers, ASTNode source) {
            this.specifiers = Collections.unmodifiableList(new ArrayList<>(specifiers));
            this.source = source;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "specifiers", specifiers, "source", source);
        }
    }

    public static final class ImportDefaultSpecifier extends ASTNode {
        public final ASTNode local;

        public ImportDefaultSpecifier(ASTNode local) {
            this.local = local;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "local", local);
        }
    }

    public static final class ImportNamespaceSpecifier extends ASTNode {
        public final ASTNode local;

        public ImportNamespaceSpecifier(ASTNode local) {
            this.local = local;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "local", local);
        }
    }

    public static final class ImportSpecifier extends ASTNode {
        public final ASTNode imported;
        public final ASTNode local;

        public ImportSpecifier(ASTNode imported, ASTNode local) {
            this.imported = imported;
            this.local = local;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "imported", imported, "local", local);
        }
    }

    public static final class ExportNamedDeclaration extends ASTNode {
        public final ASTNode declaration;
        public final List<ASTNode> specifiers;
        public final ASTNode source;

        public ExportNamedDeclaration(ASTNode declaration, List<ASTNode> specifiers, ASTNode source) {
            this.declaration = declaration;
            this.specifiers = Collections.unmodifiableList(new ArrayList<>(specifiers));
            this.source = source;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "declaration", declaration, "specifiers", specifiers, "source", source);
        }
    }

    public static final class ExportDefaultDeclaration extends ASTNode {
        public final ASTNode declaration;

        public ExportDefaultDeclaration(ASTNode declaration) {
            this.declaration = declaration;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "declaration", declaration);
        }
    }

    public static final class ExportAllDeclaration extends ASTNode {
        public final ASTNode exported;
        public final ASTNode source;

        public ExportAllDeclaration(ASTNode exported, ASTNode source) {
            this.exported = exported;
            this.source = source;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "exported", exported, "source", source);
        }
    }

    public static final class ExportSpecifier extends ASTNode {
        public final ASTNode local;
        public final ASTNode exported;

        public ExportSpecifier(ASTNode local, ASTNode exported) {
            this.local = local;
            this.exported = exported;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "local", local, "exported", exported);
        }
    }

    public static final class ImportExpression extends ASTNode {
        public final ASTNode source;
        public final ASTNode options;

        public ImportExpression(ASTNode source, ASTNode options) {
            this.source = source;
            this.options = options;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "source", source, "options", options);
        }
    }

    public static final class MetaProperty extends ASTNode {
        public final ASTNode meta;
        public final ASTNode property;

        public MetaProperty(ASTNode meta, ASTNode property) {
            this.meta = meta;
            this.property = property;
        }

        @Override public String prettyPrint(String indent) {
            return render(indent, "meta", meta, "property", property);
        }
    }
}

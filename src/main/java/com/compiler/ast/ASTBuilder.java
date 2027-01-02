package com.compiler.ast;

import com.compiler.ast.Nodes.*;
import com.compiler.parser.generated.JavaScriptParser.*;
import com.compiler.parser.generated.JavaScriptParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public final class ASTBuilder extends JavaScriptParserBaseVisitor<ASTNode> {
    // Temporary result for grammar rules that collect siblings without an AST parent.
    private static final class Siblings extends ASTNode {
        final List<ASTNode> nodes;
        Siblings(List<ASTNode> nodes) { this.nodes = nodes; }
        @Override public String prettyPrint(String indent) {
            throw new IllegalStateException("Unattached sibling list");
        }
    }

    private ASTNode node(ParseTree tree) {
        return tree == null ? null : visit(tree);
    }

    private Identifier id(TerminalNode token) {
        return token == null ? null : new Identifier(token.getText());
    }

    private List<ASTNode> list(ParseTree tree) {
        ASTNode result = node(tree);
        if (result == null) return List.of();
        if (result instanceof Siblings) return ((Siblings) result).nodes;
        return List.of(result);
    }

    private List<ASTNode> map(List<? extends ParseTree> trees) {
        List<ASTNode> nodes = new ArrayList<>();
        for (ParseTree tree : trees) nodes.add(visit(tree));
        return nodes;
    }

    // Mixed rules (e.g. statements and imports) must retain their relative order.
    private List<ASTNode> ordered(ParserRuleContext ctx) {
        List<ASTNode> nodes = new ArrayList<>();
        if (ctx.children != null) {
            for (ParseTree child : ctx.children) {
                if (child instanceof ParserRuleContext) nodes.addAll(list(child));
            }
        }
        return nodes;
    }

    private List<ASTNode> slots(ParserRuleContext ctx) {
        List<ASTNode> elements = new ArrayList<>();
        boolean empty = true;
        for (ParseTree child : ctx.children) {
            if (child instanceof ParserRuleContext) {
                elements.add(visit(child));
                empty = false;
            } else if (",".equals(child.getText())) {
                if (empty) elements.add(null);
                empty = true;
            }
        }
        return elements;
    }

    private ASTNode pattern(ASTNode target, ExpressionContext value) {
        return value == null ? target : new AssignmentPattern(target, visit(value));
    }

    private ASTNode memberName(IdentifierNameContext name, TerminalNode privateName) {
        return name != null ? visit(name) : new PrivateIdentifier(privateName.getText());
    }

    private boolean computed(ParserRuleContext key) {
        return "[".equals(key.getStart().getText());
    }

    private boolean isStatic(ParserRuleContext ctx) {
        return ctx.getParent().getParent() instanceof ClassElementFromClassStaticModifierContext
                && ((ClassElementFromClassStaticModifierContext) ctx.getParent().getParent())
                    .classStaticModifier() != null;
    }

    @Override
    public ASTNode visitStatementFromBlock(StatementFromBlockContext c) {
        return node(c.block());
    }

    @Override
    public ASTNode visitStatementFromIfStatement(StatementFromIfStatementContext c) {
        return node(c.ifStatement());
    }

    @Override
    public ASTNode visitStatementFromSwitchStatement(StatementFromSwitchStatementContext c) {
        return node(c.switchStatement());
    }

    @Override
    public ASTNode visitStatementFromForStatement(StatementFromForStatementContext c) {
        return node(c.forStatement());
    }

    @Override
    public ASTNode visitStatementFromForInStatement(StatementFromForInStatementContext c) {
        return node(c.forInStatement());
    }

    @Override
    public ASTNode visitStatementFromForOfStatement(StatementFromForOfStatementContext c) {
        return node(c.forOfStatement());
    }

    @Override
    public ASTNode visitStatementFromWhileStatement(StatementFromWhileStatementContext c) {
        return node(c.whileStatement());
    }

    @Override
    public ASTNode visitStatementFromDoWhileStatement(StatementFromDoWhileStatementContext c) {
        return node(c.doWhileStatement());
    }

    @Override
    public ASTNode visitStatementFromTryStatement(StatementFromTryStatementContext c) {
        return node(c.tryStatement());
    }

    @Override
    public ASTNode visitStatementFromLabelledStatement(StatementFromLabelledStatementContext c) {
        return node(c.labelledStatement());
    }

    @Override
    public ASTNode visitStatementFromClassDeclaration(StatementFromClassDeclarationContext c) {
        return node(c.classDeclaration());
    }

    @Override
    public ASTNode visitStatementFromFunctionDeclaration(StatementFromFunctionDeclarationContext c) {
        return node(c.functionDeclaration());
    }

    @Override
    public ASTNode visitStatementFromAsyncFunctionDeclaration(StatementFromAsyncFunctionDeclarationContext c) {
        return node(c.asyncFunctionDeclaration());
    }

    @Override
    public ASTNode visitStatementFromMember2Statement(StatementFromMember2StatementContext c) {
        return node(c.member2Statement());
    }

    @Override
    public ASTNode visitMember2StatementFromVariableStatement(Member2StatementFromVariableStatementContext c) {
        return node(c.variableStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromExpressionStatement(Member2StatementFromExpressionStatementContext c) {
        return node(c.expressionStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromReturnStatement(Member2StatementFromReturnStatementContext c) {
        return node(c.returnStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromBreakStatement(Member2StatementFromBreakStatementContext c) {
        return node(c.breakStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromContinueStatement(Member2StatementFromContinueStatementContext c) {
        return node(c.continueStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromThrowStatement(Member2StatementFromThrowStatementContext c) {
        return node(c.throwStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromDebuggerStatement(Member2StatementFromDebuggerStatementContext c) {
        return node(c.debuggerStatement());
    }

    @Override
    public ASTNode visitMember2StatementFromEmptyStatement(Member2StatementFromEmptyStatementContext c) {
        return node(c.emptyStatement());
    }

    @Override
    public ASTNode visitBindingTargetFromBindingIdentifier(BindingTargetFromBindingIdentifierContext c) {
        return node(c.bindingIdentifier());
    }

    @Override
    public ASTNode visitBindingTargetFromBindingPattern(BindingTargetFromBindingPatternContext c) {
        return node(c.bindingPattern());
    }

    @Override
    public ASTNode visitBuildBindingIdentifier(BuildBindingIdentifierContext c) {
        return node(c.identifier());
    }

    @Override
    public ASTNode visitBindingPatternFromArrayBindingPattern(BindingPatternFromArrayBindingPatternContext c) {
        return node(c.arrayBindingPattern());
    }

    @Override
    public ASTNode visitBindingPatternFromObjectBindingPattern(BindingPatternFromObjectBindingPatternContext c) {
        return node(c.objectBindingPattern());
    }

    @Override
    public ASTNode visitBuildForBinding(BuildForBindingContext c) {
        return node(c.bindingTarget());
    }

    @Override
    public ASTNode visitCatchParameterFromBindingIdentifier(CatchParameterFromBindingIdentifierContext c) {
        return node(c.bindingIdentifier());
    }

    @Override
    public ASTNode visitCatchParameterFromBindingPattern(CatchParameterFromBindingPatternContext c) {
        return node(c.bindingPattern());
    }

    @Override
    public ASTNode visitClassMemberFromClassConstructor(ClassMemberFromClassConstructorContext c) {
        return node(c.classConstructor());
    }

    @Override
    public ASTNode visitClassMemberFromClassGetter(ClassMemberFromClassGetterContext c) {
        return node(c.classGetter());
    }

    @Override
    public ASTNode visitClassMemberFromClassSetter(ClassMemberFromClassSetterContext c) {
        return node(c.classSetter());
    }

    @Override
    public ASTNode visitClassMemberFromClassMethod(ClassMemberFromClassMethodContext c) {
        return node(c.classMethod());
    }

    @Override
    public ASTNode visitClassMemberFromClassField(ClassMemberFromClassFieldContext c) {
        return node(c.classField());
    }

    @Override
    public ASTNode visitArrowBodyFromFunctionBody(ArrowBodyFromFunctionBodyContext c) {
        return node(c.functionBody());
    }

    @Override
    public ASTNode visitArrowBodyFromExpression(ArrowBodyFromExpressionContext c) {
        return node(c.expression());
    }

    @Override
    public ASTNode visitBuildProgram(BuildProgramContext c) {
        return new Program(ordered(c));
    }

    @Override
    public ASTNode visitBuildStatementsEntry(BuildStatementsEntryContext c) {
        return new Program(map(c.member2Statement()));
    }

    @Override
    public ASTNode visitBuildStatementList(BuildStatementListContext c) {
        return new Siblings(map(c.statement()));
    }

    @Override
    public ASTNode visitBuildBlock(BuildBlockContext c) {
        return new BlockStatement(map(c.statement()));
    }

    @Override
    public ASTNode visitBuildFunctionBody(BuildFunctionBodyContext c) {
        return new BlockStatement(list(c.statementList()));
    }

    @Override
    public ASTNode visitVariableStatementFromVAR(VariableStatementFromVARContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.variableDeclarationList()));
    }

    @Override
    public ASTNode visitVariableStatementFromLET(VariableStatementFromLETContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.variableDeclarationList()));
    }

    @Override
    public ASTNode visitVariableStatementFromCONST(VariableStatementFromCONSTContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.constDeclarationList()));
    }

    @Override
    public ASTNode visitForInitializerFromVAR(ForInitializerFromVARContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.variableDeclarationList()));
    }

    @Override
    public ASTNode visitForInitializerFromLET(ForInitializerFromLETContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.variableDeclarationList()));
    }

    @Override
    public ASTNode visitForInitializerFromCONST(ForInitializerFromCONSTContext c) {
        return new VariableDeclaration(c.getStart().getText(), list(c.constDeclarationList()));
    }

    @Override
    public ASTNode visitForInitializerFromExpressionSequence(ForInitializerFromExpressionSequenceContext c) {
        return node(c.expressionSequence());
    }

    @Override
    public ASTNode visitBuildVariableDeclarationList(BuildVariableDeclarationListContext c) {
        return new Siblings(map(c.variableDeclaration()));
    }

    @Override
    public ASTNode visitBuildConstDeclarationList(BuildConstDeclarationListContext c) {
        return new Siblings(map(c.constDeclaration()));
    }

    @Override
    public ASTNode visitVariableDeclarationFromBindingIdentifier(VariableDeclarationFromBindingIdentifierContext c) {
        return new VariableDeclarator(node(c.bindingIdentifier()), node(c.expression()));
    }

    @Override
    public ASTNode visitVariableDeclarationFromBindingPattern(VariableDeclarationFromBindingPatternContext c) {
        return new VariableDeclarator(node(c.bindingPattern()), node(c.expression()));
    }

    @Override
    public ASTNode visitBuildConstDeclaration(BuildConstDeclarationContext c) {
        return new VariableDeclarator(node(c.bindingTarget()), node(c.expression()));
    }

    @Override
    public ASTNode visitBuildArrayBindingPattern(BuildArrayBindingPatternContext c) {
        return new ArrayPattern(slots(c));
    }

    @Override
    public ASTNode visitBuildBindingRestElement(BuildBindingRestElementContext c) {
        return new RestElement(node(c.bindingIdentifier()));
    }

    @Override
    public ASTNode visitBuildObjectBindingPattern(BuildObjectBindingPatternContext c) {
        List<ASTNode> properties = map(c.bindingProperty());
        if (c.bindingIdentifier() != null) properties.add(new RestElement(node(c.bindingIdentifier())));
        return new ObjectPattern(properties);
    }

    @Override
    public ASTNode visitBindingPropertyFromBindingPropertyName(BindingPropertyFromBindingPropertyNameContext c) {
        return new Property(node(c.bindingPropertyName()), node(c.bindingElement()), "init", computed(c.bindingPropertyName()), false);
    }

    @Override
    public ASTNode visitBindingPropertyFromBindingIdentifier(BindingPropertyFromBindingIdentifierContext c) {
        ASTNode key = node(c.bindingIdentifier());
        return new Property(key, pattern(key, c.expression()), "init", false, true);
    }

    @Override
    public ASTNode visitBindingPropertyNameFromIdentifierName(BindingPropertyNameFromIdentifierNameContext c) {
        return node(c.identifierName());
    }

    @Override
    public ASTNode visitBindingPropertyNameFromSTRING(BindingPropertyNameFromSTRINGContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitBindingPropertyNameFromNumericLiteral(BindingPropertyNameFromNumericLiteralContext c) {
        return node(c.numericLiteral());
    }

    @Override
    public ASTNode visitBindingPropertyNameFromLBRACKET(BindingPropertyNameFromLBRACKETContext c) {
        return node(c.expression());
    }

    @Override
    public ASTNode visitPropertyNameFromIdentifierName(PropertyNameFromIdentifierNameContext c) {
        return node(c.identifierName());
    }

    @Override
    public ASTNode visitPropertyNameFromSTRING(PropertyNameFromSTRINGContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitPropertyNameFromNumericLiteral(PropertyNameFromNumericLiteralContext c) {
        return node(c.numericLiteral());
    }

    @Override
    public ASTNode visitPropertyNameFromLBRACKET(PropertyNameFromLBRACKETContext c) {
        return node(c.expression());
    }

    @Override
    public ASTNode visitBuildBindingElement(BuildBindingElementContext c) {
        return pattern(node(c.bindingTarget()), c.expression());
    }

    @Override
    public ASTNode visitBuildFormalParameter(BuildFormalParameterContext c) {
        return pattern(node(c.bindingTarget()), c.expression());
    }

    @Override
    public ASTNode visitBuildForDeclaration(BuildForDeclarationContext c) {
        return new VariableDeclaration(c.getStart().getText(), List.of(new VariableDeclarator(node(c.forBinding()), null)));
    }

    @Override
    public ASTNode visitBuildExpressionStatement(BuildExpressionStatementContext c) {
        return new ExpressionStatement(node(c.expressionSequence()));
    }

    @Override
    public ASTNode visitBuildReturnStatement(BuildReturnStatementContext c) {
        return new ReturnStatement(node(c.expressionSequence()));
    }

    @Override
    public ASTNode visitBuildThrowStatement(BuildThrowStatementContext c) {
        return new ThrowStatement(node(c.expressionSequence()));
    }

    @Override
    public ASTNode visitBuildBreakStatement(BuildBreakStatementContext c) {
        return new BreakStatement(id(c.IDENTIFIER()));
    }

    @Override
    public ASTNode visitBuildContinueStatement(BuildContinueStatementContext c) {
        return new ContinueStatement(id(c.IDENTIFIER()));
    }

    @Override
    public ASTNode visitBuildDebuggerStatement(BuildDebuggerStatementContext c) {
        return new DebuggerStatement();
    }

    @Override
    public ASTNode visitBuildEmptyStatement(BuildEmptyStatementContext c) {
        return new EmptyStatement();
    }

    @Override
    public ASTNode visitEosFromSEMICOLON(EosFromSEMICOLONContext c) {
        return null;
    }

    @Override
    public ASTNode visitEosFromLineTerminatorAhead(EosFromLineTerminatorAheadContext c) {
        return null;
    }

    @Override
    public ASTNode visitBuildIfStatement(BuildIfStatementContext c) {
        return new IfStatement(node(c.expressionSequence()), node(c.statement(0)), node(c.statement(1)));
    }

    @Override
    public ASTNode visitBuildSwitchStatement(BuildSwitchStatementContext c) {
        List<ASTNode> cases = ordered(c);
        ASTNode discriminant = cases.remove(0);
        return new SwitchStatement(discriminant, cases);
    }

    @Override
    public ASTNode visitBuildCaseClause(BuildCaseClauseContext c) {
        return new SwitchCase(node(c.expressionSequence()), map(c.statement()));
    }

    @Override
    public ASTNode visitBuildDefaultClause(BuildDefaultClauseContext c) {
        return new SwitchCase(null, map(c.statement()));
    }

    @Override
    public ASTNode visitBuildForStatement(BuildForStatementContext c) {
        return new ForStatement(node(c.forInitializer()), node(c.test), node(c.update), node(c.statement()));
    }

    @Override
    public ASTNode visitBuildForInStatement(BuildForInStatementContext c) {
        return new ForInStatement(c.forDeclaration() != null ? node(c.forDeclaration()) : node(c.expression()), node(c.expressionSequence()), node(c.statement()));
    }

    @Override
    public ASTNode visitBuildForOfStatement(BuildForOfStatementContext c) {
        ASTNode left = c.forDeclaration() != null ? node(c.forDeclaration()) : node(c.expression(0));
        return new ForOfStatement(left, node(c.expression(c.expression().size() - 1)), node(c.statement()), c.AWAIT() != null);
    }

    @Override
    public ASTNode visitBuildWhileStatement(BuildWhileStatementContext c) {
        return new WhileStatement(node(c.expressionSequence()), node(c.statement()));
    }

    @Override
    public ASTNode visitBuildDoWhileStatement(BuildDoWhileStatementContext c) {
        return new DoWhileStatement(node(c.expressionSequence()), node(c.statement()));
    }

    @Override
    public ASTNode visitBuildLabelledStatement(BuildLabelledStatementContext c) {
        return new LabeledStatement(node(c.identifier()), node(c.statement()));
    }

    @Override
    public ASTNode visitBuildTryStatement(BuildTryStatementContext c) {
        ASTNode handler = c.CATCH() != null ? new CatchClause(node(c.catchParameter()), node(c.block(1))) : null;
        ASTNode cleanup = c.FINALLY() != null ? node(c.block(c.block().size() - 1)) : null;
        return new TryStatement(node(c.block(0)), handler, cleanup);
    }

    @Override
    public ASTNode visitBuildExpressionSequence(BuildExpressionSequenceContext c) {
        List<ASTNode> expressions = map(c.expression());
        return expressions.size() == 1 ? expressions.get(0) : new SequenceExpression(expressions);
    }

    @Override
    public ASTNode visitDotMemberExpr(DotMemberExprContext c) {
        return new MemberExpression(node(c.expression()), memberName(c.identifierName(), c.PRIVATE_IDENTIFIER()), false, false);
    }

    @Override
    public ASTNode visitOptionalChainExpr(OptionalChainExprContext c) {
        ASTNode object = node(c.expression());
        if (c.arguments() != null) return new CallExpression(object, list(c.arguments()), true);
        ASTNode property = c.LBRACKET() != null ? node(c.expressionSequence()) : memberName(c.identifierName(), c.PRIVATE_IDENTIFIER());
        return new MemberExpression(object, property, c.LBRACKET() != null, true);
    }

    @Override
    public ASTNode visitComputedMemberExpr(ComputedMemberExprContext c) {
        return new MemberExpression(node(c.expression()), node(c.expressionSequence()), true, false);
    }

    @Override
    public ASTNode visitCallExpr(CallExprContext c) {
        return new CallExpression(node(c.expression()), list(c.arguments()), false);
    }

    @Override
    public ASTNode visitPostfixExpr(PostfixExprContext c) {
        return new UpdateExpression(c.op.getText(), node(c.expression()), false);
    }

    @Override
    public ASTNode visitPrefixExpr(PrefixExprContext c) {
        ASTNode argument = node(c.expression());
        if (c.AWAIT() != null) return new AwaitExpression(argument);
        if (c.INC() != null || c.DEC() != null) return new UpdateExpression(c.op.getText(), argument, true);
        return new UnaryExpression(c.op.getText(), argument);
    }

    @Override
    public ASTNode visitPowerExpr(PowerExprContext c) {
        return new BinaryExpression(c.POW().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitProductExpr(ProductExprContext c) {
        return new BinaryExpression(c.op.getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitSumExpr(SumExprContext c) {
        return new BinaryExpression(c.op.getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitShiftExpr(ShiftExprContext c) {
        return new BinaryExpression(c.op.getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitRelationExpr(RelationExprContext c) {
        return new BinaryExpression(c.op.getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitEqualityExpr(EqualityExprContext c) {
        return new BinaryExpression(c.op.getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitBitAndExpr(BitAndExprContext c) {
        return new BinaryExpression(c.BIT_AND().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitBitXorExpr(BitXorExprContext c) {
        return new BinaryExpression(c.BIT_XOR().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitBitOrExpr(BitOrExprContext c) {
        return new BinaryExpression(c.BIT_OR().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitLogicalAndExpr(LogicalAndExprContext c) {
        return new LogicalExpression(c.AND().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitLogicalOrExpr(LogicalOrExprContext c) {
        return new LogicalExpression(c.OR().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitCoalesceExpr(CoalesceExprContext c) {
        return new LogicalExpression(c.NULLISH().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitAssignmentOrConditionalExpr(AssignmentOrConditionalExprContext c) {
        if (c.QUESTION() != null) return new ConditionalExpression(node(c.expression(0)), node(c.expression(1)), node(c.expression(2)));
        return new AssignmentExpression(c.assignmentOperator().getText(), node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitPrimaryValueExpr(PrimaryValueExprContext c) {
        return node(c.primary());
    }

    @Override
    public ASTNode visitBuildAssignmentOperator(BuildAssignmentOperatorContext c) {
        return null;
    }

    @Override
    public ASTNode visitBuildArguments(BuildArgumentsContext c) {
        return new Siblings(map(c.argument()));
    }

    @Override
    public ASTNode visitBuildArgument(BuildArgumentContext c) {
        ASTNode value = node(c.expression());
        return c.ELLIPSIS() != null ? new SpreadElement(value) : value;
    }

    @Override
    public ASTNode visitBuildArrayElement(BuildArrayElementContext c) {
        ASTNode value = node(c.expression());
        return c.ELLIPSIS() != null ? new SpreadElement(value) : value;
    }

    @Override
    public ASTNode visitPrimaryFromArrowFunction(PrimaryFromArrowFunctionContext c) {
        return node(c.arrowFunction());
    }

    @Override
    public ASTNode visitPrimaryFromFunctionExpression(PrimaryFromFunctionExpressionContext c) {
        return node(c.functionExpression());
    }

    @Override
    public ASTNode visitPrimaryFromClassExpression(PrimaryFromClassExpressionContext c) {
        return node(c.classExpression());
    }

    @Override
    public ASTNode visitPrimaryFromDynamicImport(PrimaryFromDynamicImportContext c) {
        return node(c.dynamicImport());
    }

    @Override
    public ASTNode visitPrimaryFromImportMeta(PrimaryFromImportMetaContext c) {
        return node(c.importMeta());
    }

    @Override
    public ASTNode visitPrimaryFromNewExpression(PrimaryFromNewExpressionContext c) {
        return node(c.newExpression());
    }

    @Override
    public ASTNode visitPrimaryFromTemplateLiteral(PrimaryFromTemplateLiteralContext c) {
        return node(c.templateLiteral());
    }

    @Override
    public ASTNode visitPrimaryFromArrayLiteral(PrimaryFromArrayLiteralContext c) {
        return node(c.arrayLiteral());
    }

    @Override
    public ASTNode visitPrimaryFromObjectLiteral(PrimaryFromObjectLiteralContext c) {
        return node(c.objectLiteral());
    }

    @Override
    public ASTNode visitPrimaryFromTHIS(PrimaryFromTHISContext c) {
        return new ThisExpression();
    }

    @Override
    public ASTNode visitPrimaryFromSUPER(PrimaryFromSUPERContext c) {
        return new Super();
    }

    @Override
    public ASTNode visitPrimaryFromLiteral(PrimaryFromLiteralContext c) {
        return node(c.literal());
    }

    @Override
    public ASTNode visitPrimaryFromYieldExpression(PrimaryFromYieldExpressionContext c) {
        return node(c.yieldExpression());
    }

    @Override
    public ASTNode visitPrimaryFromIdentifier(PrimaryFromIdentifierContext c) {
        return node(c.identifier());
    }

    @Override
    public ASTNode visitPrimaryFromLPAREN(PrimaryFromLPARENContext c) {
        return node(c.expressionSequence());
    }

    @Override
    public ASTNode visitBuildYieldExpression(BuildYieldExpressionContext c) {
        return new YieldExpression(node(c.expression()), c.MUL() != null);
    }

    @Override
    public ASTNode visitBuildNewExpression(BuildNewExpressionContext c) {
        return new NewExpression(node(c.newTarget()), list(c.arguments()));
    }

    @Override
    public ASTNode visitBuildNewTarget(BuildNewTargetContext c) {
        ASTNode target = node(c.primary());
        for (ParseTree part : c.children) {
            if (part instanceof IdentifierNameContext || part instanceof ExpressionSequenceContext) {
                target = new MemberExpression(target, visit(part), part instanceof ExpressionSequenceContext, false);
            } else if (part instanceof TerminalNode && part.getText().startsWith("#")) {
                target = new MemberExpression(target, new PrivateIdentifier(part.getText()), false, false);
            }
        }
        return target;
    }

    @Override
    public ASTNode visitLiteralFromNULL_LITERAL(LiteralFromNULL_LITERALContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitLiteralFromBOOLEAN_LITERAL(LiteralFromBOOLEAN_LITERALContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitLiteralFromSTRING(LiteralFromSTRINGContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitLiteralFromREGEX(LiteralFromREGEXContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitLiteralFromNumericLiteral(LiteralFromNumericLiteralContext c) {
        return node(c.numericLiteral());
    }

    @Override
    public ASTNode visitBuildNumericLiteral(BuildNumericLiteralContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitBuildArrayLiteral(BuildArrayLiteralContext c) {
        return new ArrayExpression(slots(c));
    }

    @Override
    public ASTNode visitBuildObjectLiteral(BuildObjectLiteralContext c) {
        return new ObjectExpression(map(c.propertyAssignment()));
    }

    @Override
    public ASTNode visitAccessorProperty(AccessorPropertyContext c) {
        return new Property(node(c.propertyName()), new FunctionExpression(null, list(c.formalParameterList()), node(c.functionBody()), false, false), c.IDENTIFIER().getText(), computed(c.propertyName()), false);
    }

    @Override
    public ASTNode visitValueProperty(ValuePropertyContext c) {
        return new Property(node(c.propertyName()), node(c.expression()), "init", computed(c.propertyName()), false);
    }

    @Override
    public ASTNode visitMethodProperty(MethodPropertyContext c) {
        return new Property(node(c.propertyName()), new FunctionExpression(null, list(c.formalParameterList()), node(c.functionBody()), false, false), "init", computed(c.propertyName()), false);
    }

    @Override
    public ASTNode visitSpreadProperty(SpreadPropertyContext c) {
        return new SpreadElement(node(c.expression()));
    }

    @Override
    public ASTNode visitShortProperty(ShortPropertyContext c) {
        ASTNode key = node(c.identifier());
        return new Property(key, key, "init", false, true);
    }

    @Override
    public ASTNode visitBuildIdentifier(BuildIdentifierContext c) {
        return new Identifier(c.getText());
    }

    @Override
    public ASTNode visitBuildIdentifierName(BuildIdentifierNameContext c) {
        return new Identifier(c.getText());
    }

    @Override
    public ASTNode visitBuildTemplateLiteral(BuildTemplateLiteralContext c) {
        return new TemplateLiteral(map(c.templateLiteralPart()));
    }

    @Override
    public ASTNode visitTemplateLiteralPartFromTEMPLATE_TEXT(TemplateLiteralPartFromTEMPLATE_TEXTContext c) {
        return new TemplateElement(c.getText());
    }

    @Override
    public ASTNode visitTemplateLiteralPartFromTEMPLATE_EXPR_START(TemplateLiteralPartFromTEMPLATE_EXPR_STARTContext c) {
        return node(c.expressionSequence());
    }

    @Override
    public ASTNode visitBuildFunctionDeclaration(BuildFunctionDeclarationContext c) {
        return new FunctionDeclaration(id(c.IDENTIFIER()), list(c.formalParameters()), node(c.functionBody()), false, c.MUL() != null);
    }

    @Override
    public ASTNode visitBuildAsyncFunctionDeclaration(BuildAsyncFunctionDeclarationContext c) {
        return new FunctionDeclaration(id(c.IDENTIFIER(1)), list(c.formalParameters()), node(c.functionBody()), true, c.MUL() != null);
    }

    @Override
    public ASTNode visitBuildClassDeclaration(BuildClassDeclarationContext c) {
        List<ASTNode> tail = list(c.classTail());
        return new ClassDeclaration(node(c.bindingIdentifier()), tail.get(0), tail.get(1));
    }

    @Override
    public ASTNode visitFunctionExpressionFromFUNCTION(FunctionExpressionFromFUNCTIONContext c) {
        return new FunctionExpression(id(c.IDENTIFIER()), list(c.formalParameters()), node(c.functionBody()), false, c.MUL() != null);
    }

    @Override
    public ASTNode visitFunctionExpressionFromAsyncFunctionExpression(FunctionExpressionFromAsyncFunctionExpressionContext c) {
        return node(c.asyncFunctionExpression());
    }

    @Override
    public ASTNode visitBuildAsyncFunctionExpression(BuildAsyncFunctionExpressionContext c) {
        return new FunctionExpression(id(c.IDENTIFIER(1)), list(c.formalParameters()), node(c.functionBody()), true, c.MUL() != null);
    }

    @Override
    public ASTNode visitBuildClassExpression(BuildClassExpressionContext c) {
        List<ASTNode> tail = list(c.classTail());
        return new ClassExpression(node(c.bindingIdentifier()), tail.get(0), tail.get(1));
    }

    @Override
    public ASTNode visitBuildFormalParameters(BuildFormalParametersContext c) {
        return new Siblings(list(c.formalParameterList()));
    }

    @Override
    public ASTNode visitFormalParameterListFromRestParameter(FormalParameterListFromRestParameterContext c) {
        return new Siblings(ordered(c));
    }

    @Override
    public ASTNode visitFormalParameterListFromFormalParameter(FormalParameterListFromFormalParameterContext c) {
        return new Siblings(ordered(c));
    }

    @Override
    public ASTNode visitBuildRestParameter(BuildRestParameterContext c) {
        return new RestElement(node(c.bindingTarget()));
    }

    @Override
    public ASTNode visitAsyncArrowFunction(AsyncArrowFunctionContext c) {
        return new ArrowFunctionExpression(list(c.arrowParameters()), node(c.arrowBody()), true);
    }

    @Override
    public ASTNode visitOrdinaryArrowFunction(OrdinaryArrowFunctionContext c) {
        return new ArrowFunctionExpression(list(c.arrowParameters()), node(c.arrowBody()), false);
    }

    @Override
    public ASTNode visitArrowParametersFromBindingIdentifier(ArrowParametersFromBindingIdentifierContext c) {
        return node(c.bindingIdentifier());
    }

    @Override
    public ASTNode visitArrowParametersFromFormalParameters(ArrowParametersFromFormalParametersContext c) {
        return node(c.formalParameters());
    }

    @Override
    public ASTNode visitBuildClassTail(BuildClassTailContext c) {
        return new Siblings(java.util.Arrays.asList(node(c.expression()), node(c.classBody())));
    }

    @Override
    public ASTNode visitBuildClassBody(BuildClassBodyContext c) {
        return new ClassBody(ordered(c));
    }

    @Override
    public ASTNode visitClassElementFromSEMICOLON(ClassElementFromSEMICOLONContext c) {
        return null;
    }

    @Override
    public ASTNode visitClassElementFromClassStaticModifier(ClassElementFromClassStaticModifierContext c) {
        return node(c.classMember());
    }

    @Override
    public ASTNode visitBuildClassStaticModifier(BuildClassStaticModifierContext c) {
        return null;
    }

    @Override
    public ASTNode visitBuildClassConstructor(BuildClassConstructorContext c) {
        ASTNode value = new FunctionExpression(null, list(c.formalParameters()), node(c.functionBody()), false, false);
        return new MethodDefinition(id(c.IDENTIFIER()), value, "constructor", false, isStatic(c));
    }

    @Override
    public ASTNode visitBuildClassMethod(BuildClassMethodContext c) {
        ASTNode value = new FunctionExpression(null, list(c.formalParameters()), node(c.functionBody()), false, c.MUL() != null);
        return new MethodDefinition(node(c.classMemberName()), value, "method", computed(c.classMemberName()), isStatic(c));
    }

    @Override
    public ASTNode visitBuildClassGetter(BuildClassGetterContext c) {
        ASTNode value = new FunctionExpression(null, List.of(), node(c.functionBody()), false, false);
        return new MethodDefinition(node(c.classMemberName()), value, "get", computed(c.classMemberName()), isStatic(c));
    }

    @Override
    public ASTNode visitBuildClassSetter(BuildClassSetterContext c) {
        ASTNode value = new FunctionExpression(null, list(c.formalParameter()), node(c.functionBody()), false, false);
        return new MethodDefinition(node(c.classMemberName()), value, "set", computed(c.classMemberName()), isStatic(c));
    }

    @Override
    public ASTNode visitBuildClassField(BuildClassFieldContext c) {
        return new PropertyDefinition(node(c.classMemberName()), node(c.expression()), computed(c.classMemberName()), isStatic(c));
    }

    @Override
    public ASTNode visitClassMemberNameFromPropertyName(ClassMemberNameFromPropertyNameContext c) {
        return node(c.propertyName());
    }

    @Override
    public ASTNode visitClassMemberNameFromPRIVATE_IDENTIFIER(ClassMemberNameFromPRIVATE_IDENTIFIERContext c) {
        return new PrivateIdentifier(c.getText());
    }

    @Override
    public ASTNode visitBuildImportDeclaration(BuildImportDeclarationContext c) {
        return new ImportDeclaration(list(c.importClause()), c.STRING() != null ? new Literal(c.STRING().getText()) : node(c.fromClause()));
    }

    @Override
    public ASTNode visitImportClauseFromBindingIdentifier(ImportClauseFromBindingIdentifierContext c) {
        List<ASTNode> specs = new ArrayList<>();
        specs.add(new ImportDefaultSpecifier(node(c.bindingIdentifier())));
        specs.addAll(list(c.namespaceImport()));
        specs.addAll(list(c.namedImports()));
        return new Siblings(specs);
    }

    @Override
    public ASTNode visitImportClauseFromNamespaceImport(ImportClauseFromNamespaceImportContext c) {
        return node(c.namespaceImport());
    }

    @Override
    public ASTNode visitImportClauseFromNamedImports(ImportClauseFromNamedImportsContext c) {
        return node(c.namedImports());
    }

    @Override
    public ASTNode visitBuildNamespaceImport(BuildNamespaceImportContext c) {
        return new ImportNamespaceSpecifier(node(c.bindingIdentifier()));
    }

    @Override
    public ASTNode visitBuildNamedImports(BuildNamedImportsContext c) {
        return new Siblings(map(c.importSpecifier()));
    }

    @Override
    public ASTNode visitImportSpecifierFromBindingIdentifier(ImportSpecifierFromBindingIdentifierContext c) {
        ASTNode local = node(c.bindingIdentifier());
        return new ImportSpecifier(local, local);
    }

    @Override
    public ASTNode visitImportSpecifierFromModuleName(ImportSpecifierFromModuleNameContext c) {
        return new ImportSpecifier(node(c.moduleName()), node(c.bindingIdentifier()));
    }

    @Override
    public ASTNode visitExportDefinition(ExportDefinitionContext c) {
        return new ExportNamedDeclaration(ordered(c).get(0), List.of(), null);
    }

    @Override
    public ASTNode visitExportDefault(ExportDefaultContext c) {
        return new ExportDefaultDeclaration(ordered(c).get(0));
    }

    @Override
    public ASTNode visitExportAll(ExportAllContext c) {
        return new ExportAllDeclaration(node(c.moduleName()), node(c.fromClause()));
    }

    @Override
    public ASTNode visitExportNamed(ExportNamedContext c) {
        return new ExportNamedDeclaration(null, map(c.exportSpecifier()), node(c.fromClause()));
    }

    @Override
    public ASTNode visitBuildExportSpecifier(BuildExportSpecifierContext c) {
        ASTNode local = node(c.moduleName(0));
        return new ExportSpecifier(local, c.asKeyword() != null ? node(c.moduleName(1)) : local);
    }

    @Override
    public ASTNode visitModuleNameFromIdentifierName(ModuleNameFromIdentifierNameContext c) {
        return node(c.identifierName());
    }

    @Override
    public ASTNode visitModuleNameFromSTRING(ModuleNameFromSTRINGContext c) {
        return new Literal(c.getText());
    }

    @Override
    public ASTNode visitBuildAsKeyword(BuildAsKeywordContext c) {
        return null;
    }

    @Override
    public ASTNode visitBuildFromClause(BuildFromClauseContext c) {
        return new Literal(c.STRING().getText());
    }

    @Override
    public ASTNode visitBuildDynamicImport(BuildDynamicImportContext c) {
        return new ImportExpression(node(c.expression(0)), node(c.expression(1)));
    }

    @Override
    public ASTNode visitBuildImportMeta(BuildImportMetaContext c) {
        return new MetaProperty(new Identifier("import"), new Identifier("meta"));
    }
}

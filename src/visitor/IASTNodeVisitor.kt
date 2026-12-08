package visitor

import ast.ASTNode
import ast.ASTNodes.Expression
import ast.ASTNodes.Expression.*
import ast.ASTNodes.Statement
import ast.ASTNodes.Statement.*

interface IASTNodeVisitor {

    fun visit(node: ASTNode?): Boolean = when (node) {
        is Statement -> visitStatement(node)
        is Expression -> visitExpression(node)
        null -> false
    }

    fun visitStatement(node: Statement) = when (node) {
        is BlockStatement -> visitBlockStatement(node)
        is DoWhileStatement -> visitDoWhileStatement(node)
        is EmptyStatement -> visitEmptyStatement(node)
        is ExpressionStatement -> visitExpressionStatement(node)
        is ForStatement -> visitForStatement(node)
        is LabeledStatement -> visitLabeledStatement(node)
        is VariableDeclaration -> visitVariableDeclaration(node)
        is WhileStatement -> visitWhileStatement(node)
        is Program -> visitProgram(node)
        is VariableDeclarator -> visitVariableDeclarator(node)
        is FunctionDeclaration -> visitFunctionDeclaration(node)
    }

    fun visitExpression(node: Expression) = when (node) {
        is ArrayExpression -> visitArrayExpression(node)
        is AssignmentExpression -> visitAssignmentExpression(node)
        is AwaitExpression -> visitAwaitExpression(node)
        is BinaryExpression -> visitBinaryExpression(node)
        is CallExpression -> visitCallExpression(node)
        is ChainExpression -> visitChainExpression(node)
        is ConditionalExpression -> visitConditionalExpression(node)
        is Identifier -> visitIdentifier(node)
        is Literal -> visitLiteral(node)
        is MemberExpression -> visitMemberExpression(node)
        is SequenceExpression -> visitSequenceExpression(node)
        is SuperExpression -> visitSuperExpression(node)
        is ThisExpression -> visitThisExpression(node)
        is UnaryExpression -> visitUnaryExpression(node)
        is UpdateExpression -> visitUpdateExpression(node)
        is YieldExpression -> visitYieldExpression(node)
    }

    fun visitLiteral(node: Literal) = when (node) {
        is Literal.Boolean -> visitBoolean(node)
        is Literal.Null -> visitNull(node)
        is Literal.Number -> visitNumber(node)
        is Literal.String -> visitString(node)
    }

    fun enter(node: ASTNode): Boolean {
        return false
    }

    fun exit(node: ASTNode) {}

    fun visitProgram(node: Program) = node visit fun() {
        for (statement in node.body) {
            if (visit(statement)) return
        }
    }

    fun visitForStatement(node: ForStatement) = node visit fun() {
        if (visit(node.init)) return
        if (visit(node.test)) return
        if (visit(node.update)) return
        if (visit(node.body)) return
    }

    fun visitWhileStatement(node: WhileStatement) = node visit fun() {
        if (visit(node.test)) return
        if (visit(node.body)) return
    }

    fun visitLabeledStatement(node: LabeledStatement) = node visit fun() {
        if (visit(node.label)) return
        if (visit(node.body)) return
    }

    fun visitExpressionStatement(node: ExpressionStatement) = node visit fun() {
        if (visit(node.expression)) return
    }

    fun visitEmptyStatement(node: EmptyStatement) = node visit {}

    fun visitDoWhileStatement(node: DoWhileStatement) = node visit fun() {
        if (visit(node.body)) return
        if (visit(node.test)) return
    }

    fun visitBlockStatement(node: BlockStatement) = node visit fun() {
        for (child in node.body) {
            if (visit(child)) return
        }
    }

    fun visitVariableDeclaration(node: VariableDeclaration) = node visit fun() {
        for (variableDeclarator in node.declarations) {
            if (visit(variableDeclarator)) return
        }
    }

    fun visitVariableDeclarator(node: VariableDeclarator) = node visit fun() {
        if (visit(node.id)) return
        if (visit(node.init)) return
    }

    fun visitFunctionDeclaration(node: FunctionDeclaration) = node visit fun() {
        if (visit(node.id)) return
        for (param in node.params) {
            if (visit(param)) return
        }
        if (visit(node.body)) return
    }

    fun visitAwaitExpression(node: AwaitExpression) = node visit fun() {
        if (visit(node.argument)) return
    }

    fun visitBinaryExpression(node: BinaryExpression) = node visit fun() {
        if (visit(node.left)) return
        if (visit(node.right)) return
    }

    fun visitCallExpression(node: CallExpression) = node visit fun() {
        if (visit(node.callee)) return
        for (argument in node.arguments) {
            if (visit(argument)) return
        }
    }

    fun visitChainExpression(node: ChainExpression) = node visit fun() {
        if (visit(node.expression)) return
    }

    fun visitConditionalExpression(node: ConditionalExpression) = node visit fun() {
        if (visit(node.test)) return
        if (visit(node.consequent)) return
        if (visit(node.alternate)) return
    }

    fun visitIdentifier(node: Identifier) = node visit {}

    fun visitBoolean(node: Literal.Boolean) = node visit {}

    fun visitNull(node: Literal.Null) = node visit {}

    fun visitNumber(node: Literal.Number) = node visit {}

    fun visitString(node: Literal.String) = node visit {}

    fun visitMemberExpression(node: MemberExpression) = node visit fun() {
        if (visit(node.`object`)) return
        if (visit(node.property)) return
    }

    fun visitSequenceExpression(node: SequenceExpression) = node visit fun() {
        for (expression in node.expressions) {
            if (visit(expression)) return
        }
    }

    fun visitArrayExpression(node: ArrayExpression) = node visit fun() {
        for (element in node.elements) {
            if (visit(element)) return
        }
    }

    fun visitUnaryExpression(node: UnaryExpression) = node visit fun() {
        if (visit(node.argument)) return
    }

    fun visitUpdateExpression(node: UpdateExpression) = node visit fun() {
        if (visit(node.argument)) return
    }

    fun visitSuperExpression(node: SuperExpression) = node visit {}

    fun visitThisExpression(node: ThisExpression) = node visit {}

    fun visitYieldExpression(node: YieldExpression) = node visit fun() {
        if (visit(node.argument)) return
    }


    fun visitAssignmentExpression(node: AssignmentExpression) = node visit fun() {
        if (visit(node.left)) return
        if (visit(node.right)) return
    }

    private inline infix fun <T : ASTNode> T.visit(crossinline block: () -> Unit): Boolean {
        if (!enter(this)) {
            block()
        }
        exit(this)
        return false
    }

}
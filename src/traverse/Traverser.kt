package traverse

import ast.ASTNode
import ast.ASTNodes.Expression
import ast.ASTNodes.Expression.*
import ast.ASTNodes.Statement
import ast.ASTNodes.Statement.*

class Traverser {

    private val pathStack = ArrayDeque<NodePath>()

    private var isStopped = false

    class Spec {

        val enters = mutableListOf<(NodePath) -> Unit>()

        var exits = mutableListOf<(NodePath) -> Unit>()

        inline fun <reified T : ASTNode> enter(crossinline block: (path: NodePath, node: T) -> Unit) = enter { path ->
            val node = path.node
            if (node is T) {
                block(path, node)
            }
        }

        inline fun <reified T : ASTNode> exit(crossinline block: (path: NodePath, node: T) -> Unit) = exit { path ->
            val node = path.node
            if (node is T) {
                block(path, node)
            }
        }

        fun enter(block: (NodePath) -> Unit) {
            enters.add(block)
        }

        fun exit(block: (NodePath) -> Unit) {
            exits.add(block)
        }

    }

    fun traverse(
        node: ASTNode?,
        spec: Spec
    ) {
        if (pathStack.isEmpty()) isStopped = false
        if (isStopped) return

        val parentPath = pathStack.lastOrNull()
        val path = NodePath(parent = parentPath, node)
        pathStack.add(path)
        spec.enters.forEach { enter -> enter(path) }

        if (path.isStopped) isStopped = true

        if (!path.isSkipped) {
            when (node) {
                is Statement -> traverseStatement(node, spec)
                is Expression -> traverseExpression(node, spec)
                null -> {}
            }
        }

        if (!isStopped && !path.isSkipped) {
            spec.exits.forEach { exit -> exit(path) }
        }

        pathStack.removeLast()
    }

    private fun traverseStatement(node: Statement, spec: Spec) = when (node) {
        is EmptyStatement, is DebuggerStatement -> {}
        is BlockStatement -> traverseBlockStatement(node, spec)
        is DoWhileStatement -> traverseDoWhileStatement(node, spec)
        is ExpressionStatement -> traverseExpressionStatement(node, spec)
        is ForStatement -> traverseForStatement(node, spec)
        is FunctionDeclaration -> traverseFunctionDeclaration(node, spec)
        is LabeledStatement -> traverseLabeledStatement(node, spec)
        is Program -> traverseProgram(node, spec)
        is VariableDeclaration -> traverseVariableDeclaration(node, spec)
        is VariableDeclarator -> traverseVariableDeclarator(node, spec)
        is WhileStatement -> traverseWhileStatement(node, spec)
        is TryStatement -> traverseTryStatement(node, spec)
        is CatchClause -> traverseCatchClause(node, spec)
        is IfStatement -> traverseIfStatement(node, spec)
        is SwitchStatement -> traverseSwitchStatement(node, spec)
        is SwitchCase -> traverseSwitchCase(node, spec)
        is BreakStatement -> traverseBreakStatement(node, spec)
        is ContinueStatement -> traverseContinueStatement(node, spec)
        is ForInStatement -> traverseForInStatement(node, spec)
        is ForOfStatement -> traverseForOfStatement(node, spec)
        is ReturnStatement -> traverseReturnStatement(node, spec)
        is ThrowStatement -> traverseThrowStatement(node, spec)
        is WithStatement -> traverseWithStatement(node, spec)
    }

    private fun traverseForInStatement(node: ForInStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseForOfStatement(node: ForOfStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseReturnStatement(node: ReturnStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseThrowStatement(node: ThrowStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseWithStatement(node: WithStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.`object`, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseBreakStatement(node: BreakStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.label, spec)
    }

    private fun traverseContinueStatement(node: ContinueStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.label, spec)
    }

    private fun traverseSwitchCase(node: SwitchCase, spec: Spec) {
        if (isStopped) return
        traverse(node.test, spec)

        for (consequent in node.consequent) {
            if (isStopped) return
            traverse(consequent, spec)
        }
    }

    private fun traverseSwitchStatement(node: SwitchStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.discriminant, spec)

        for (case in node.cases) {
            if (isStopped) return
            traverse(case, spec)
        }
    }

    private fun traverseIfStatement(node: IfStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.test, spec)

        if (isStopped) return
        traverse(node.consequent, spec)

        if (isStopped) return
        traverse(node.alternate, spec)
    }

    private fun traverseTryStatement(node: TryStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.handler, spec)

        if (isStopped) return
        traverse(node.block, spec)

        if (isStopped) return
        traverse(node.finalizer, spec)
    }

    private fun traverseCatchClause(node: CatchClause, spec: Spec){
        if (isStopped) return
        traverse(node.param, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseBlockStatement(node: BlockStatement, spec: Spec) {
        for (statement in node.body) {
            if (isStopped) return
            traverse(statement, spec)
        }
    }

    private fun traverseDoWhileStatement(node: DoWhileStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.body, spec)

        if (isStopped) return
        traverse(node.test, spec)
    }

    private fun traverseForStatement(node: ForStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.init, spec)

        if (isStopped) return
        traverse(node.test, spec)

        if (isStopped) return
        traverse(node.update, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseFunctionDeclaration(
        node: FunctionDeclaration,
        spec: Spec
    ) {
        if (isStopped) return
        traverse(node.id, spec)

        for (param in node.params) {
            if (isStopped) return
            traverse(param, spec)
        }

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseLabeledStatement(node: LabeledStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.label, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseVariableDeclaration(
        node: VariableDeclaration,
        spec: Spec
    ) {
        for (declaration in node.declarations) {
            if (isStopped) return
            traverse(declaration, spec)
        }
    }

    private fun traverseVariableDeclarator(
        node: VariableDeclarator,
        spec: Spec
    ) {
        if (isStopped) return
        traverse(node.id, spec)

        if (isStopped) return
        traverse(node.init, spec)
    }

    private fun traverseWhileStatement(node: WhileStatement, spec: Spec) {
        if (isStopped) return
        traverse(node.test, spec)

        if (isStopped) return
        traverse(node.body, spec)
    }

    private fun traverseExpressionStatement(
        node: ExpressionStatement,
        spec: Spec
    ) {
        if (isStopped) return
        traverse(node.expression, spec)
    }

    private fun traverseProgram(node: Program, spec: Spec) {
        for (statement in node.body) {
            if (isStopped) return
            traverse(statement, spec)
        }
    }

    private fun traverseExpression(node: Expression, spec: Spec) = when (node) {
        is Identifier, is Literal, is SuperExpression, is ThisExpression -> {}
        is AssignmentPattern -> traverseAssignmentPattern(node, spec)
        is ObjectExpression -> traverseObjectExpression(node, spec)
        is ObjectPattern -> traverseObjectPattern(node, spec)
        is Property -> traverseProperty(node, spec)
        is ArrayExpression -> traverseArrayExpression(node, spec)
        is ArrayPattern -> traverseArrayPattern(node, spec)
        is AssignmentExpression -> traverseAssignmentExpression(node, spec)
        is AwaitExpression -> traverseAwaitExpression(node, spec)
        is LogicalExpression -> traverseLogicalExpression(node, spec)
        is BinaryExpression -> traverseBinaryExpression(node, spec)
        is CallExpression -> traverseCallExpression(node, spec)
        is ChainExpression -> traverseChainExpression(node, spec)
        is ConditionalExpression -> traverseConditionalExpression(node, spec)
        is MemberExpression -> traverseMemberExpression(node, spec)
        is SequenceExpression -> traverseSequenceExpression(node, spec)
        is UnaryExpression -> traverseUnaryExpression(node, spec)
        is UpdateExpression -> traverseUpdateExpression(node, spec)
        is YieldExpression -> traverseYieldExpression(node, spec)
        is NewExpression -> traverseNewExpression(node, spec)
        is FunctionExpression -> traverseFunctionExpression(node, spec)
    }

    private fun traverseAssignmentPattern(node: AssignmentPattern, spec: Spec) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)
    }

    private fun traverseProperty(node: Property, spec: Spec) {
        if (isStopped) return
        traverse(node.key, spec)

        if (isStopped) return
        traverse(node.value, spec)
    }

    private fun traverseObjectExpression(node: ObjectExpression, spec: Spec) {
        for (property in node.properties) {
            if (isStopped) return
            traverse(property, spec)
        }
    }

    private fun traverseObjectPattern(node: ObjectPattern, spec: Spec) {
        for (property in node.properties) {
            if (isStopped) return
            traverse(property, spec)
        }
    }

    private fun traverseArrayPattern(node: ArrayPattern, spec: Spec) {
        for (element in node.elements) {
            if (isStopped) return
            traverse(element, spec)
        }
    }

    private fun traverseArrayExpression(node: ArrayExpression, spec: Spec) {
        for (element in node.elements) {
            if (isStopped) return
            traverse(element, spec)
        }
    }

    private fun traverseAssignmentExpression(
        node: AssignmentExpression,
        spec: Spec
    ) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)
    }

    private fun traverseAwaitExpression(node: AwaitExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseLogicalExpression(node: LogicalExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)
    }

    private fun traverseBinaryExpression(node: BinaryExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.left, spec)

        if (isStopped) return
        traverse(node.right, spec)
    }

    private fun traverseCallExpression(node: CallExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.callee, spec)

        for (argument in node.arguments) {
            if (isStopped) return
            traverse(argument, spec)
        }
    }

    private fun traverseChainExpression(node: ChainExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.expression, spec)
    }

    private fun traverseConditionalExpression(
        node: ConditionalExpression,
        spec: Spec
    ) {
        if (isStopped) return
        traverse(node.test, spec)

        if (isStopped) return
        traverse(node.consequent, spec)

        if (isStopped) return
        traverse(node.alternate, spec)
    }

    private fun traverseMemberExpression(node: MemberExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.`object`, spec)

        if (isStopped) return
        traverse(node.property, spec)
    }

    private fun traverseSequenceExpression(
        node: SequenceExpression,
        spec: Spec
    ) {
        for (expression in node.expressions) {
            if (isStopped) return
            traverse(expression, spec)
        }
    }

    private fun traverseUnaryExpression(node: UnaryExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseUpdateExpression(node: UpdateExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseYieldExpression(node: YieldExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.argument, spec)
    }

    private fun traverseNewExpression(node: NewExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.callee, spec)

        for (argument in node.arguments) {
            if (isStopped) return
            traverse(argument, spec)
        }
    }

    private fun traverseFunctionExpression(node: FunctionExpression, spec: Spec) {
        if (isStopped) return
        traverse(node.id, spec)

        for (param in node.params) {
            if (isStopped) return
            traverse(param, spec)
        }

        if (isStopped) return
        traverse(node.body, spec)
    }

}

fun traverse(
    node: ASTNode?,
    initialize: Traverser.Spec.() -> Unit,
) {
    val traverser = Traverser()
    traverser.traverse(node, Traverser.Spec().apply(initialize))
}

fun NodePath.traverse(initialize: Traverser.Spec.() -> Unit) = traverse(node, initialize)
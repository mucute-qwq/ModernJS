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
        key: String?,
        listKey: String? = null,
        spec: Spec,
        node: ASTNode?,
    ) {
        if (pathStack.isEmpty()) isStopped = false
        if (isStopped) return

        val parentPath = pathStack.lastOrNull()
        val path = NodePath(key = key, listKey = listKey, parent = parentPath, node = node)
        pathStack.add(path)
        key?.let { key ->
            parentPath?.keys?.put(key, path)
        }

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
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseForOfStatement(node: ForOfStatement, spec: Spec) {
        if (isStopped) return
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseReturnStatement(node: ReturnStatement, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseThrowStatement(node: ThrowStatement, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseWithStatement(node: WithStatement, spec: Spec) {
        if (isStopped) return
        traverse("object", spec = spec, node = node.`object`)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseBreakStatement(node: BreakStatement, spec: Spec) {
        if (isStopped) return
        traverse("label", spec = spec, node = node.label)
    }

    private fun traverseContinueStatement(node: ContinueStatement, spec: Spec) {
        if (isStopped) return
        traverse("label", spec = spec, node = node.label)
    }

    private fun traverseSwitchCase(node: SwitchCase, spec: Spec) {
        if (isStopped) return
        traverse("test", spec = spec, node = node.test)

        for (consequent in node.consequent) {
            if (isStopped) return
            traverse("", spec = spec, node = consequent)
        }
    }

    private fun traverseSwitchStatement(node: SwitchStatement, spec: Spec) {
        if (isStopped) return
        traverse("discriminant", spec = spec, node = node.discriminant)

        if (isStopped) return
        for ([index, case] in node.cases.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "cases", spec = spec, node = case)
        }
    }

    private fun traverseIfStatement(node: IfStatement, spec: Spec) {
        if (isStopped) return
        traverse("test", spec = spec, node = node.test)

        if (isStopped) return
        traverse("consequent", spec = spec, node = node.consequent)

        if (isStopped) return
        traverse("alternate", spec = spec, node = node.alternate)
    }

    private fun traverseTryStatement(node: TryStatement, spec: Spec) {
        if (isStopped) return
        traverse("handler", spec = spec, node = node.handler)

        if (isStopped) return
        traverse("block", spec = spec, node = node.block)

        if (isStopped) return
        traverse("finalizer", spec = spec, node = node.finalizer)
    }

    private fun traverseCatchClause(node: CatchClause, spec: Spec) {
        if (isStopped) return
        traverse("param", spec = spec, node = node.param)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseBlockStatement(node: BlockStatement, spec: Spec) {
        for ([index, statement] in node.body.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "body", spec = spec, node = statement)
        }
    }

    private fun traverseDoWhileStatement(node: DoWhileStatement, spec: Spec) {
        if (isStopped) return
        traverse("body", spec = spec, node = node.body)

        if (isStopped) return
        traverse("test", spec = spec, node = node.test)
    }

    private fun traverseForStatement(node: ForStatement, spec: Spec) {
        if (isStopped) return
        traverse("init", spec = spec, node = node.init)

        if (isStopped) return
        traverse("test", spec = spec, node = node.test)

        if (isStopped) return
        traverse("update", spec = spec, node = node.update)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseFunctionDeclaration(
        node: FunctionDeclaration,
        spec: Spec
    ) {
        if (isStopped) return
        traverse("id", spec = spec, node = node.id)

        for ([index, param] in node.params.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "params", spec = spec, node = param)
        }

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseLabeledStatement(node: LabeledStatement, spec: Spec) {
        if (isStopped) return
        traverse("label", spec = spec, node = node.label)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseVariableDeclaration(
        node: VariableDeclaration,
        spec: Spec
    ) {
        for ([index, declaration] in node.declarations.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "declarations", spec = spec, node = declaration)
        }
    }

    private fun traverseVariableDeclarator(
        node: VariableDeclarator,
        spec: Spec
    ) {
        if (isStopped) return
        traverse("id", spec = spec, node = node.id)

        if (isStopped) return
        traverse("init", spec = spec, node = node.init)
    }

    private fun traverseWhileStatement(node: WhileStatement, spec: Spec) {
        if (isStopped) return
        traverse("test", spec = spec, node = node.test)

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

    private fun traverseExpressionStatement(
        node: ExpressionStatement,
        spec: Spec
    ) {
        if (isStopped) return
        traverse("expression", spec = spec, node = node.expression)
    }

    private fun traverseProgram(node: Program, spec: Spec) {
        for ([index, statement] in node.body.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "body", spec = spec, node = statement)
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
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)
    }

    private fun traverseProperty(node: Property, spec: Spec) {
        if (isStopped) return
        traverse("key", spec = spec, node = node.key)

        if (isStopped) return
        traverse("value", spec = spec, node = node.value)
    }

    private fun traverseObjectExpression(node: ObjectExpression, spec: Spec) {
        for ([index, property] in node.properties.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "properties", spec = spec, node = property)
        }
    }

    private fun traverseObjectPattern(node: ObjectPattern, spec: Spec) {
        for ([index, property] in node.properties.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "properties", spec = spec, node = property)
        }
    }

    private fun traverseArrayPattern(node: ArrayPattern, spec: Spec) {
        for ([index, element] in node.elements.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "elements", spec = spec, node = element)
        }
    }

    private fun traverseArrayExpression(node: ArrayExpression, spec: Spec) {
        for ([index, element] in node.elements.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "element", spec = spec, node = element)
        }
    }

    private fun traverseAssignmentExpression(
        node: AssignmentExpression,
        spec: Spec
    ) {
        if (isStopped) return
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)
    }

    private fun traverseAwaitExpression(node: AwaitExpression, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseLogicalExpression(node: LogicalExpression, spec: Spec) {
        if (isStopped) return
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)
    }

    private fun traverseBinaryExpression(node: BinaryExpression, spec: Spec) {
        if (isStopped) return
        traverse("left", spec = spec, node = node.left)

        if (isStopped) return
        traverse("right", spec = spec, node = node.right)
    }

    private fun traverseCallExpression(node: CallExpression, spec: Spec) {
        if (isStopped) return
        traverse("callee", spec = spec, node = node.callee)

        for ([index, argument] in node.arguments.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "arguments", spec = spec, node = argument)
        }
    }

    private fun traverseChainExpression(node: ChainExpression, spec: Spec) {
        if (isStopped) return
        traverse("expression", spec = spec, node = node.expression)
    }

    private fun traverseConditionalExpression(
        node: ConditionalExpression,
        spec: Spec
    ) {
        if (isStopped) return
        traverse("test", spec = spec, node = node.test)

        if (isStopped) return
        traverse("consequent", spec = spec, node = node.consequent)

        if (isStopped) return
        traverse("alternate", spec = spec, node = node.alternate)
    }

    private fun traverseMemberExpression(node: MemberExpression, spec: Spec) {
        if (isStopped) return
        traverse("object", spec = spec, node = node.`object`)

        if (isStopped) return
        traverse("property", spec = spec, node = node.property)
    }

    private fun traverseSequenceExpression(
        node: SequenceExpression,
        spec: Spec
    ) {
        for ([index, expression] in node.expressions.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "expressions", spec = spec, node = expression)
        }
    }

    private fun traverseUnaryExpression(node: UnaryExpression, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseUpdateExpression(node: UpdateExpression, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseYieldExpression(node: YieldExpression, spec: Spec) {
        if (isStopped) return
        traverse("argument", spec = spec, node = node.argument)
    }

    private fun traverseNewExpression(node: NewExpression, spec: Spec) {
        if (isStopped) return
        traverse("callee", spec = spec, node = node.callee)

        for ([index, argument] in node.arguments.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "arguments", spec = spec, node = argument)
        }
    }

    private fun traverseFunctionExpression(node: FunctionExpression, spec: Spec) {
        if (isStopped) return
        traverse("id", spec = spec, node = node.id)

        for ([index, param] in node.params.withIndex()) {
            if (isStopped) return
            traverse(key = index.toString(), listKey = "params", spec = spec, node = param)
        }

        if (isStopped) return
        traverse("body", spec = spec, node = node.body)
    }

}

fun traverse(
    node: ASTNode?,
    initialize: Traverser.Spec.() -> Unit,
) {
    val traverser = Traverser()
    traverser.traverse(key = null, spec = Traverser.Spec().apply(initialize), node = node)
}

fun NodePath.traverse(initialize: Traverser.Spec.() -> Unit) = traverse(node, initialize)
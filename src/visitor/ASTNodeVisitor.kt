package visitor

import ast.ASTNode
import ast.ASTNodes
import ast.ASTNodes.Statement.FunctionDeclaration
import ast.ASTNodes.Statement.VariableDeclarator
import ast.ASTScope
import interpreter.Scope

open class ASTNodeVisitor : IASTNodeVisitor {

    val paths = mutableListOf<NodePath>()

    val scopes = mutableListOf<Scope>()

    val scope: Scope get() = scopes.last()

    open fun enter(path: NodePath) {}

    open fun exit(path: NodePath) {}

    override fun enter(node: ASTNode) = enterPath(node) { path ->
        resolveScopeIfNeeded(path)
        resolveBindingIfNeeded(path)
    }

    override fun exit(node: ASTNode) = exitPath()

    private fun resolveScopeIfNeeded(path: NodePath) {
        if (path.node !is ASTScope) return

        val parent = scopes.lastOrNull()
        val scope = Scope(parent)
        parent?.children?.add(scope)
        scopes.add(scope)
    }

    private fun resolveBindingIfNeeded(path: NodePath) {
        when (val node = path.node) {
            is VariableDeclarator -> {
                scope.registerBinding(path, node.id.name)
            }

            is FunctionDeclaration -> {
                scope.registerBinding(path, node.id.name)
            }

            else -> {}
        }
    }

    private fun enterPath(node: ASTNode, block: (NodePath) -> Unit): Boolean {
        val parent = paths.lastOrNull()
        val path = NodePath(parent, node)

        enter(path)

        if (!path.isRemoved) {
            paths.add(path)
            parent?.children?.add(path)
            block(path)
        }

        return path.isSkipped
    }

    private fun exitPath() {
        exit(paths.last())
    }

}
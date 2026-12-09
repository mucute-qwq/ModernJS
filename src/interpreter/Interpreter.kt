package interpreter

import ast.ASTNode
import ast.ASTNodes.Expression.Identifier
import ast.ASTNodes.Statement.FunctionDeclaration
import ast.ASTNodes.Statement.VariableDeclarator
import ast.ASTScopeNode
import traverse.traverse
import java.util.*

class Interpreter(
    val node: ASTNode,
) {

    fun interpret() {
        val scopes = Stack<Scope>()

        traverse(node) {

            enter<ASTScopeNode> { _, _ ->
                val parentScope = scopes.lastOrNull()
                val scope = Scope(parentScope)
                scopes.push(scope)
                parentScope?.children?.add(scope)
            }

            enter<VariableDeclarator> { path, node ->
                val scope = scopes.peek()
                if (node.id is Identifier) {
                    scope.addBinding(path, (node.id as Identifier).name)
                }
            }

            enter<FunctionDeclaration> { path, node ->
                val scope = scopes.peek()
                scope.addBinding(path, node.id.name)
            }

        }

        traverse(node) {
            enter<Identifier>() { path, node ->
                // val binding = scopes.peek().getBinding(node.name) ?: error("${node.name} is not defined")
            }
        }

        // println(scopes)
    }

}
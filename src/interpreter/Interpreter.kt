package interpreter

import ast.ASTNode
import ast.ASTNodes.Expression.*
import ast.ASTNodes.Statement.*
import ast.ASTScopeNode
import traverse.NodePath
import traverse.traverse
import util.Binding
import util.Scope
import value.*

class Interpreter(
    val node: ASTNode,
) {

    private val scopes = ArrayDeque<Scope>()

    fun interpret(): JSValue {

        traverse(node) {
            scopes.clear()

            enter<ASTScopeNode> { _, _ ->
                val parentScope = scopes.lastOrNull()
                val scope = Scope(parentScope)
                scopes.add(scope)
                parentScope?.children?.add(scope)
            }

            exit<VariableDeclarator> { path, node ->
                val scope = scopes.last()
                val id = node.id
                val kind = (path.parentNode!! as VariableDeclaration).kind

                if (id is Identifier && kind === VariableDeclaration.Kind.Var) {
                    scope.addBinding(
                        path,
                        id.name,
                        JSUndefined,
                        Binding.Kind.Variable(kind)
                    )
                }
            }

            enter<FunctionDeclaration> { path, node ->
                val scope = scopes.last()
                scope.addBinding(path, node.id.name, JSNull, Binding.Kind.Function)
            }

        }

        var result: JSValue = JSUndefined

        traverse(node) {

            exit<VariableDeclarator> { path, node ->
                val scope = scopes.last()
                val id = node.id
                val kind = (path.parentNode!! as VariableDeclaration).kind

                if (id is Identifier) {
                    scope.addBinding(
                        path,
                        id.name,
                        calculate(path["init"]),
                        Binding.Kind.Variable(kind)
                    )
                }
            }

            exit<ExpressionStatement> { path, _ ->
                result = calculate(path["expression"])
            }

        }

        return result
    }

    private fun calculate(path: NodePath): JSValue {
        return when (val expression = path.node) {
            is BinaryExpression -> calculateBinary(path)
            is Identifier if path.parentNode !is FunctionDeclaration && path.parentNode !is VariableDeclarator -> {
                val binding = scopes.last()
                    .getBinding(expression.name)

                binding?.value ?: error("${expression.name} is not defined")
            }

            is Literal.String -> JSString(expression.value)
            is Literal.Number -> JSNumber(expression.value)
            is Literal.Boolean -> JSBoolean(expression.value)
            is Literal.Null -> JSNull
            null -> JSUndefined
            else -> error("Cannot calculate expression $expression")
        }
    }

    private fun calculateBinary(path: NodePath): JSValue {
        val node = (path.node as BinaryExpression)
        val left = calculate(path["left"])
        val right = calculate(path["right"])

        return when (node.operator) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> left / right
            else -> error("Cannot calculate operator ${node.operator}")
        }
    }

}
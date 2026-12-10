package interpreter

import ast.ASTNode
import ast.ASTNodes
import ast.ASTNodes.Expression
import ast.ASTNodes.Expression.BinaryExpression
import ast.ASTNodes.Expression.Identifier
import ast.ASTNodes.Expression.Literal
import ast.ASTNodes.Statement.FunctionDeclaration
import ast.ASTNodes.Statement.VariableDeclaration
import ast.ASTScopeNode
import traverse.traverse
import util.Scope
import value.JSValue
import value.JSValues
import value.div
import value.minus
import value.plus
import value.times
import java.util.*

class Interpreter(
    val node: ASTNode,
) {

    fun interpret(): JSValue {
        val scopes = Stack<Scope>()

        traverse(node) {

            enter<ASTScopeNode> { _, _ ->
                val parentScope = scopes.lastOrNull()
                val scope = Scope(parentScope)
                scopes.push(scope)
                parentScope?.children?.add(scope)
            }

            enter<VariableDeclaration> { path, node ->
                path.skip()
                val scope = scopes.peek()
                for (declaration in node.declarations) {
                    val id = declaration.id
                    if (id is Identifier) {
                        scope.addBinding(path, id.name)
                    }
                }
            }

            enter<FunctionDeclaration> { path, node ->
                val scope = scopes.peek()
                scope.addBinding(path, node.id.name)
            }

        }

        var result: JSValue = JSValues.Undefined

        traverse(node) {

            enter<ASTNodes.Statement.ExpressionStatement> { _, node ->
                result = calculate(node.expression)
            }

        }

        return result
    }

    private fun calculate(expression: Expression) = when (expression) {
        is BinaryExpression -> calculateBinaryOrLogical(expression.left, expression.operator, expression.right)
        is Literal.String -> JSValues.String(expression.value)
        is Literal.Number -> JSValues.Number(expression.value)
        is Literal.Boolean -> JSValues.Boolean(expression.value)
        is Literal.Null -> JSValues.Null
        else -> error("Cannot calculate expression $expression")
    }

    private fun calculateBinaryOrLogical(left: Expression, operator: String, right: Expression): JSValue {
        val left = calculate(left)
        val right = calculate(right)

        return when (operator) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> left / right
            else -> error("Cannot calculate operator $operator")
        }
    }

}
package interpreter

import ast.ASTNode
import visitor.ASTNodeVisitor

class Interpreter() : ASTNodeVisitor() {

    fun interpret(node: ASTNode) {
        paths.clear()
        scopes.clear()

        visit(node)
        println(paths.joinToString(separator = "\n"))
        println("-----------------------------------")
        println(scopes.joinToString(separator = "\n"))
    }

}
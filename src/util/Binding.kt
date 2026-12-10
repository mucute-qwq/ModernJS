package util

import ast.ASTNodes.Statement.VariableDeclaration
import traverse.NodePath
import value.JSValue

data class Binding(
    var path: NodePath,
    var id: String,
    var value: JSValue,
    var kind: Kind,
) {

    sealed interface Kind {
        data class Variable(val kind: VariableDeclaration.Kind) : Kind
        data object Function : Kind
    }

}
package interpreter

import visitor.NodePath

data class Binding(
    var path: NodePath,
    var id: String,
    var scope: Scope,
) {

    override fun toString() = "Binding(id=$id, path=$path)"

}
package interpreter

import visitor.NodePath

data class Scope(
    var parent: Scope? = null,
    var children: MutableList<Scope> = mutableListOf(),
    var bindings: MutableList<Binding> = mutableListOf(),
) {

    fun registerBinding(
        path: NodePath,
        id: String
    ) {
        bindings.add(Binding(path, id, this))
    }

    fun getOwnBinding(id: String): Binding? = bindings.find { it.id == id }

    fun getBinding(id: String): Binding? = getOwnBinding(id) ?: parent?.getBinding(id)

    fun hasOwnBinding(id: String): Boolean = getOwnBinding(id) != null

    fun hasBinding(id: String): Boolean = getBinding(id) != null

    override fun toString() = "Scope(bindings=$bindings)"

}
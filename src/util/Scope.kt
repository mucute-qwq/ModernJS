package util

import traverse.NodePath
import value.JSValue

data class Scope(
    var parent: Scope? = null,
    var bindings: MutableList<Binding> = mutableListOf(),
    var children: MutableList<Scope> = mutableListOf(),
) {

    fun addBinding(path: NodePath, id: String, value: JSValue, kind: Binding.Kind) = bindings.add(Binding(path, id, value, kind))

    fun removeBinding(id: String) = bindings.removeIf { it.id == id }

    fun getOwnBinding(id: String) = bindings.find { it.id == id }

    fun getBinding(id: String): Binding? = getOwnBinding(id) ?: parent?.getBinding(id)

    fun hasOwnBinding(id: String) = getOwnBinding(id) != null

    fun hasBinding(id: String) = getBinding(id) != null

    fun isTopLevelScope() = parent == null

    fun getTopLevelScope(): Scope = parent?.getTopLevelScope() ?: this


}
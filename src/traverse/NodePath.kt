package traverse

import ast.ASTNode

data class NodePath(
    var key: String? = null,
    var listKey: String? = null,
    var parent: NodePath? = null,
    var node: ASTNode? = null,
    var keys: MutableMap<String, NodePath> = LinkedHashMap(),
) {

    inline val parentNode: ASTNode? get() = parent?.node

    var isSkipped: Boolean = false
        private set

    var isStopped: Boolean = false
        private set

    var isRemoved: Boolean = false
        private set

    fun replace(node: ASTNode?) {
        this.node = node
    }

    fun skip() {
        isSkipped = true
    }

    fun stop() {
        isStopped = true
        skip()
    }

    fun remove() {
        key?.let { key ->
            parent?.keys?.remove(key)
        }
        key = null
        parent = null
        node = null
        keys.clear()

        isSkipped = true
        isRemoved = true
    }

    operator fun get(key: String) = keys[key] ?: error("$key not found")

    override fun toString() = "NodePath(node=$node, isSkipped=$isSkipped, isRemoved=$isRemoved)"

}
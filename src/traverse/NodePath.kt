package traverse

import ast.ASTNode

data class NodePath(
    var parent: NodePath? = null,
    var node: ASTNode? = null,
    var children: MutableList<NodePath> = mutableListOf()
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
        node = null
        parent?.children?.remove(this)
        parent = null
        children.clear()
        isSkipped = true
        isRemoved = true
    }

    override fun toString() = "NodePath(node=$node, isSkipped=$isSkipped, isRemoved=$isRemoved)"

}
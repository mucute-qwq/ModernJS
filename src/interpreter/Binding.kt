package interpreter

import traverse.NodePath

data class Binding(
    var path: NodePath,
    var id: String = ""
)
package ir.hamqadam.core.features.atlas.dto

import ir.hamqadam.core.features.atlas.model.NodeType
import java.util.UUID

data class NodeDto(val id: UUID, val title: String, val type: NodeType, val hasChildren: Boolean)
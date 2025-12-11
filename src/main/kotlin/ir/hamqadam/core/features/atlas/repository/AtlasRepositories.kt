package ir.hamqadam.core.features.atlas.repository

import ir.hamqadam.core.features.atlas.model.KnowledgeNode
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface AtlasRepository : JpaRepository<KnowledgeNode, UUID> {
    fun findAllByParentIsNull(): List<KnowledgeNode> // Root spaces
    fun findAllByParentId(parentId: UUID): List<KnowledgeNode>
}
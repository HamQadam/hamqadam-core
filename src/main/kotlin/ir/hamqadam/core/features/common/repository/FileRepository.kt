package ir.hamqadam.core.features.common.repository

import ir.hamqadam.core.features.content.model.Document
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface FileRepository : JpaRepository<Document, UUID> {
    fun findByParentEntityTypeAndParentEntityId(entityType: String, entityId: UUID): List<Document>
}

package ir.hamqadam.core.repository.common

import ir.hamqadam.core.model.content.Document
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface FileRepository : JpaRepository<Document, UUID> {
    fun findByParentEntityTypeAndParentEntityId(entityType: String, entityId: UUID): List<Document>
}

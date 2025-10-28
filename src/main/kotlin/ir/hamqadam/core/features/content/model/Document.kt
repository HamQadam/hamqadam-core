package ir.hamqadam.core.features.content.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a file or document uploaded to the system.
 * This entity is polymorphic and can be attached to any other entity.
 * Example: To attach a file to a Task with ID 'abc', create a Document with:
 * parentEntityId = 'abc', parentEntityType = "TASK"
 */
@Entity
@Table(name = "documents")
class Document( // Renamed from File
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val fileName: String,

    @Column(nullable = false)
    val fileUrl: String,

    val mimeType: String?,
    val sizeInBytes: Long?,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    val uploader: User,

    // Polymorphic association to link a document to its parent (Project, Task, etc.)
    val parentEntityId: UUID,
    @Column(length = 50)
    val parentEntityType: String, // e.g., "PROJECT", "TASK"

    val createdAt: Instant = Instant.now()
)
package ir.hamqadam.core.model.content

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a user-generated comment, attachable to any other entity.
 *
 * This entity uses a polymorphic relationship via `parentEntityId` and
 * `parentEntityType` to link to Posts, Projects, Tasks, etc.
 * It also supports threading via a self-referencing `parentComment` relationship.
 */
@Entity
@Table(name = "comments")
class Comment(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    // --- Polymorphic Parent Link ---
    @Column(nullable = false)
    val parentEntityId: UUID,
    @Column(nullable = false, length = 50)
    val parentEntityType: String, // e.g., "POST", "PROJECT"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: User,

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    // --- Threading Support ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    var parentComment: Comment?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: CommentStatus = CommentStatus.APPROVED,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
)

enum class CommentStatus {
    PENDING_APPROVAL, APPROVED, REJECTED, HIDDEN
}
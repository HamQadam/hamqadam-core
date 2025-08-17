package ir.hamqadam.core.model.content

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.shared.I18nString
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * A versatile polymorphic content entity.
 * A Post can exist independently or belong to another entity like a Project.
 */
@Entity
@Table(name = "posts")
class Post(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    // --- Polymorphic Parent Link (FIXED: Changed to var) ---
    @Column(name = "parent_entity_id")
    var parentEntityId: UUID? = null,

    @Column(name = "parent_entity_type", length = 50)
    var parentEntityType: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val postType: PostType,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val authorType: AuthorType,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var title: I18nString,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: User,

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var contentBody: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PostStatus = PostStatus.DRAFT,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    var updatedAt: Instant = Instant.now()
)

enum class PostType {
    ARTICLE, PROJECT_PROPOSAL, TEAM_INTRODUCTION, EVENT_DETAILS, ROUTINE_DEFINITION, ANNOUNCEMENT
}

enum class PostStatus { DRAFT, PUBLISHED, ARCHIVED }
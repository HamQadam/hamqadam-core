package ir.hamqadam.core.model.content

import Section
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
 *
 * A Post can exist independently (e.g., a blog article) or belong to another
 * entity like a Project or Team (e.g., a project description).
 * This "parent" relationship is managed via two fields:
 * - `parentEntityId`: Stores the UUID of the parent.
 * - `parentEntityType`: A string discriminator (e.g., "PROJECT", "TEAM")
 * to identify the parent's table.
 *
 * This approach avoids complex inheritance mapping and keeps the model flexible.
 */
@Entity
@Table(name = "posts")
class Post(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    // --- Polymorphic Parent Link ---
    val parentEntityId: UUID?,
    @Column(length = 50)
    val parentEntityType: String?, // e.g., "PROJECT", "TEAM"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val postType: PostType,

//    // --- Polymorphic Author Link ---
//    val authorId: UUID,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val authorType: AuthorType,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var title: I18nString,

//    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
//    @OrderBy("displayOrder ASC")
//    val sections: MutableList<Section> = mutableListOf(),


    // --- AUTHOR FIX ---
    // The authorId and authorType fields are now correctly represented by this single relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: User,


    // Use TEXT type for potentially long content
    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var contentBody: String, // Assuming content is Markdown or similar, not i18n for now.


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PostStatus = PostStatus.DRAFT, // DRAFT, PUBLISHED, ARCHIVED

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now(),
)

enum class PostType {
    ARTICLE, PROJECT_PROPOSAL, TEAM_INTRODUCTION, EVENT_DETAILS, ROUTINE_DEFINITION, ANNOUNCEMENT
}

enum class PostStatus { DRAFT, PUBLISHED, ARCHIVED }

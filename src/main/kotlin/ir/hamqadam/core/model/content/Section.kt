package ir.hamqadam.core.model.content

import ir.hamqadam.core.model.content.Post
import jakarta.persistence.*
import java.util.UUID

/**
 * Represents a single, modular block of content within a Post.
 * A Post is composed of one or more sections, which can contain HTML,
 * images, videos, or other embeddable content.
 */
@Entity
@Table(name = "sections")
class Section(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    /**
     * The post this section belongs to. This is a standard, non-polymorphic relationship
     * as a section is always part of a post.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    val post: Post,

    /**
     * The order in which this section should appear within the post.
     */
    @Column(nullable = false)
    var displayOrder: Int = 0,

    /**
     * The main content of the section, typically stored as an HTML string.
     * This provides flexibility for rich text, links, and inline media.
     */
    @Lob
    @Column(columnDefinition = "TEXT")
    var htmlContent: String?,

    // --- Polymorphic Relationship for Attachments ---
    /**
     * The ID of an attached entity, such as a File, Image, or Video.
     * This allows associating any type of media entity with a section.
     */
    val attachmentId: UUID?,

    /**
     * The type of the attached entity.
     * Example: "FILE", "IMAGE_GALLERY", "VIDEO_EMBED"
     */
    @Column(length = 50)
    val attachmentType: String?,
)
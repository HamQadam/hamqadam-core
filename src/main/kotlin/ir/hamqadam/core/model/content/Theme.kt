package ir.hamqadam.core.model.content

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a visual theme (e.g., custom CSS) that can be applied to various entities.
 * This allows users or teams to customize the appearance of their profiles,
 * projects, or posts.
 */
@Entity
@Table(name = "themes")
class Theme(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    /**
     * The name of the theme. Example: "Dark Mode", "Minimalist Blue".
     */
    @Column(nullable = false)
    var name: String,

    /**
     * The actual CSS rules that define the theme.
     * The front-end will apply this CSS when the theme is active.
     */
    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var cssRules: String,

    // --- Polymorphic Relationship for Application ---
    /**
     * The ID of the entity that this theme is applied to.
     */
    @Column(nullable = false)
    val targetEntityId: UUID,

    /**
     * The type of the entity the theme is applied to.
     * Example: "USER_PROFILE", "TEAM_PAGE", "PROJECT_DASHBOARD"
     */
    @Column(nullable = false, length = 50)
    val targetEntityType: String,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
)
package ir.hamqadam.core.model.gamification

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a narrative or thematic story used for gamification purposes.
 * A Story provides a thematic backdrop (e.g., a fantasy setting) for entities
 * like Leagues, Challenges, or Seasons to create a more immersive user experience.
 * The front-end can use this data to build a themed UI.
 */
@Entity
@Table(name = "stories")
class Story(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    /**
     * A unique, human-readable key to programmatically identify the story.
     * Example: "DRAGON_LEAGUE_SEASON_1", "WINTER_FESTIVAL_2025"
     */
    @Column(nullable = false, unique = true)
    var key: String,

    /**
     * The official title of the story, displayed to users.
     * Example: "Season 1: The Dragon's Awakening"
     */
    @Column(nullable = false)
    var title: String,

    /**
     * A detailed narrative description that sets the scene and mood.
     * Can contain rich text or markdown to be rendered by the client.
     */
    @Lob
    @Column(columnDefinition = "TEXT")
    var description: String?,

    /**
     * A URL to a banner image or artwork that visually represents the story.
     */
    var imageUrl: String?,

    // --- Polymorphic Relationship ---
    /**
     * The ID of the entity this story is associated with.
     * This allows a story to be attached to any other entity in the system.
     */
    @Column(nullable = false)
    val parentEntityId: UUID,

    /**
     * The type of the entity this story is associated with.
     * Example: "LEAGUE", "CHALLENGE", "PROJECT"
     */
    @Column(nullable = false, length = 50)
    val parentEntityType: String,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
)
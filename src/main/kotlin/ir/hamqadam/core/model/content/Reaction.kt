package ir.hamqadam.core.model.content

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a user's reaction to another entity (e.g., a "like" on a post or comment).
 *
 * This is a polymorphic entity designed to track engagement across different types of content.
 * The `parentEntityId` and `parentEntityType` fields link a reaction to any other document
 * in the database, making the system extensible.
 */
@Entity
@Table(
    name = "reactions",
    uniqueConstraints = [UniqueConstraint(columnNames = ["reacter_user_id", "parent_entity_id", "parent_entity_type", "reaction_type"])]
)
class Reaction(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 50)
    val reactionType: String, // e.g., "LIKE", "HEART", "CELEBRATE"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reacter_user_id", nullable = false)
    val reacter: User,

    // Polymorphic association to the parent entity
    @Column(nullable = false)
    val parentEntityId: UUID,

    @Column(nullable = false, length = 50)
    val parentEntityType: String, // e.g., "POST", "COMMENT", "PROJECT"

    val createdAt: Instant = Instant.now()
)
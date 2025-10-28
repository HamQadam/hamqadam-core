package ir.hamqadam.core.features.journey.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.*

/**
 * Represents the presence of a user within a specific journey.
 *
 * A JourneyPresence is not just a link between a user and a journey,
 * but an active record of their participation — including how they entered,
 * what intent they had, and what role they currently play.
 *
 * This entity reflects the *living presence* of a participant in a journey.
 */
@Entity
@Table(
    name = "journey_presence",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id"])]
)
class JourneyPresence(

    @Id
    val id: UUID = UUID.randomUUID(),

    /** The journey this member belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    var journey: Journey,

    /**
     * The user participating in this journey.
     * Each user can only be a member of one journey at a time.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    val user: User,

    /**
     * The role this member currently holds in the journey.
     * Roles represent functional or symbolic states of participation
     * (e.g., VISIONARY, BUILDER, EXPLORER).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    var role: JourneyRole? = null,

    /**
     * How the member entered the journey (e.g., invitation, discovery, mission, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    val entryPoint: JourneyEntryPoint? = null,

    /** Optional intent or motivation for joining the journey. */
    val intent: String? = null,

    /**
     * Contextual data or historical role records for this member.
     * This could include transitions between roles or metadata about their activity.
     * Note: Mapping complex types (Map<String, JourneyRoleRecord>) usually requires a converter.
     */
    @Transient
    val context: Map<String, JourneyRoleRecord> = emptyMap(),

    /**
     * The current state of this presence within the journey.
     * Reflects whether the member is active, paused, or has left the journey.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var state: PresenceState = PresenceState.ACTIVE,

    /** The timestamp when this user joined the journey. */
    @Column(nullable = false, updatable = false)
    val joinedAt: Instant = Instant.now()
)

/**
 * Defines possible roles within a journey.
 *
 * Each role represents a distinct mode of contribution or awareness
 * within the collective journey process.
 */
enum class JourneyRole {
    VISIONARY,   // Defines vision and meaning of the journey
    ARCHITECT,   // Designs the structure and framework
    CREATOR,     // Generates ideas, content, or the core substance
    BUILDER,     // Realizes and implements the journey in action
    CONNECTOR,   // Bridges participants, maintains flow and collaboration
    EXPLORER,    // Discovers new directions and possibilities
    CURATOR,     // Refines, selects, and preserves meaningful elements
    ANALYST,     // Observes, measures, and extracts insights
    GUARDIAN     // Protects values, ethics, and integrity of the journey
}

/**
 * Defines how a user initially enters a journey.
 */
enum class JourneyEntryPoint {
    INVITATION,  // Invited by another participant or the system
    DISCOVERY,   // Found or joined independently through exploration
    MISSION,     // Joined as part of a specific goal or mission
    CALL,        // Responded to an inner or external calling
    RETURN       // Rejoining a journey after prior participation
}

/**
 * Represents a record of a user's role activity over time.
 * Used to track transitions or evolution of a participant's contribution.
 */
data class JourneyRoleRecord(
    val role: JourneyRole,
    val activatedAt: Instant,
    val deactivatedAt: Instant? = null
)

/**
 * Indicates the current participation state of a journey member.
 */
enum class PresenceState {
    ACTIVE,    // Currently engaged in the journey
    PAUSED,    // Temporarily inactive or observing
    COMPLETED, // Finished their intended journey phase
    LEFT       // Has permanently left the journey
}

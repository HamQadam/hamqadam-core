package ir.hamqadam.core.features.journey.model

import ir.hamqadam.core.features.infrastructure.model.Infrastructure
import jakarta.persistence.*
import java.time.Instant
import java.util.*

/**
 * Represents a living journey — a collective process that evolves
 * through shared intention, participation, and transformation.
 *
 * A Journey connects people, context, and structure around a meaningful purpose.
 */
@Entity
@Table(name = "journeys")
class Journey(

    @Id
    val id: UUID = UUID.randomUUID(),

    /** A unique, URL-friendly identifier (e.g., "creative-lab-2025"). */
    @Column(nullable = false, unique = true)
    var handle: String,

    /** The display name or title of the journey. */
    @Column(nullable = false)
    var name: String,

    /** A short narrative or overview of the journey. */
    @Column(length = 2048)
    var description: String? = null,

    /** The core intention or purpose that gives meaning to the journey. */
    @Column(length = 1024)
    var intention: String? = null,

    /** The archetypal mode or spirit of the journey. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var mode: JourneyMode = JourneyMode.EXPLORATION,

    /** The structural pattern or path type (linear, open, cyclical, etc.). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var path: JourneyPath = JourneyPath.LINEAR,

    /** The current operational or lifecycle state of the journey. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var state: JourneyState = JourneyState.ACTIVE,

    /** The environment or platform supporting this journey. */
    @OneToOne(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "infrastructure_id", referencedColumnName = "id")
    var infrastructure: Infrastructure? = null,

    /** All active members participating in this journey. */
    @OneToMany(mappedBy = "journey", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    var members: MutableSet<JourneyPresence> = mutableSetOf(),

    /** Invitations for new participants to join the journey. */
    @OneToMany(mappedBy = "journey", cascade = [CascadeType.ALL], orphanRemoval = true)
    var invites: MutableSet<JourneyInvite> = mutableSetOf(),

    /** Creation timestamp. */
    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    /** Last update timestamp. */
    @Column(nullable = false)
    var updatedAt: Instant = Instant.now(),
) {

    /** Synchronizes infrastructure relationship. */
    fun linkInfrastructure(infrastructure: Infrastructure) {
        this.infrastructure = infrastructure
        infrastructure.journey = this
    }

    /** Adds a new member to the journey, maintaining both sides. */
    fun addMember(presence: JourneyPresence) {
        members.add(presence)
        presence.journey = this
    }
}

/**
 * Defines the general *spirit* or *mode* of a journey.
 */
enum class JourneyMode {
    EXPLORATION,   // Open-ended discovery and experimentation
    CREATION,      // Building or manifesting something new
    COLLABORATION, // Collective synergy and shared growth
    REFLECTION,    // Inner exploration, insight, and learning
    TRANSFORMATION // Deep change or evolution of form/meaning
}

/**
 * Defines the structural pattern or flow of a journey.
 */
enum class JourneyPath {
    LINEAR,     // Step-by-step progression toward a goal
    SPIRAL,     // Cyclical growth, revisiting with new insight
    MODULAR,    // Independent stages connected by theme
    OPEN,       // Free-form exploration without fixed order
    NETWORKED   // Many-to-many co-evolving pathways
}

/**
 * Represents the lifecycle state of a journey.
 */
enum class JourneyState {
    DRAFT,      // Being designed or not yet public
    ACTIVE,     // Currently in motion with participants
    PAUSED,     // Temporarily inactive
    COMPLETED,  // Successfully concluded
    ARCHIVED    // Preserved for reference, no longer active
}

package ir.hamqadam.core.features.journey.model

import jakarta.persistence.*
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

/**
 * Represents a temporary reservation or "draft" of a Journey before it is fully created.
 *
 * A reservation is used when a user (often unregistered or pre-authenticated) begins
 * defining a journey concept — e.g., giving it a name, purpose, and role — but has not
 * yet finalized or claimed it.
 *
 * Once claimed, it can be transformed into a full Journey entity and marked as claimed.
 */
@Entity
@Table(name = "journey_reservations", uniqueConstraints = [UniqueConstraint(columnNames = ["token"])])
class JourneyReservation(

    /** Unique identifier for this reservation. */
    @Id
    val id: UUID = UUID.randomUUID(),

    /** A unique, unguessable token given to the user to claim this reservation later. */
    @Column(unique = true, nullable = false, length = 64)
    val token: String = UUID.randomUUID().toString().replace("-", ""),

    /** Suggested handle for the future journey (unique if claimed). */
    @Column(nullable = false, length = 128)
    var handle: String,

    /** Human-readable name of the future journey. */
    @Column(nullable = false)
    var name: String,

    /** Optional description or purpose of this journey. */
    @Column(length = 2048)
    var description: String? = null,

    /** The chosen or intended path for this journey (e.g., CREATION, GROWTH, etc.). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var path: JourneyPath,

    /** The creator’s intended role in this journey once it is created. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var creatorRole: JourneyRole,

    /** Optional raw intent or context of creation (e.g., why it was started). */
    @Column(length = 512)
    var intent: String? = null,

    /** When the reservation expires and becomes invalid (default: 24 hours). */
    @Column(nullable = false)
    val expiresAt: Instant = Instant.now().plus(1, ChronoUnit.DAYS),

    /** Current lifecycle state of the reservation. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: JourneyReservationStatus = JourneyReservationStatus.PENDING,

    /** When this draft was initially created. */
    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
)

/**
 * Represents the lifecycle state of a JourneyReservation.
 */
enum class JourneyReservationStatus {
    /** The reservation is valid and awaiting claim. */
    PENDING,

    /** The reservation has been claimed and converted into a Journey. */
    CLAIMED,

    /** The reservation expired without being claimed. */
    EXPIRED,

    /** The reservation was manually cancelled by the system or user. */
    CANCELLED
}

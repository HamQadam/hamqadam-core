package ir.hamqadam.core.features.journey.model

import jakarta.persistence.*
import java.time.Instant
import java.util.*

/**
 * Represents an invitation that allows someone to join a journey.
 *
 * Each invite contains a unique code that can be shared via a link or email.
 * It is bound to a specific Journey and may include context about the inviter,
 * invitee, and expiration policy.
 */
@Entity
@Table(
    name = "journey_invites",
    uniqueConstraints = [UniqueConstraint(columnNames = ["code"])]
)
class JourneyInvite(

    /** Unique identifier of this invite. */
    @Id
    val id: UUID = UUID.randomUUID(),

    /** A unique, unguessable code used in the invitation link. */
    @Column(nullable = false, unique = true, length = 32)
    val code: String = UUID.randomUUID()
        .toString()
        .replace("-", "")
        .substring(0, 16),

    /** The journey this invitation belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    var journey: Journey,

    /** Optional user who created/sent this invitation. */
    @Column(nullable = true)
    var inviterId: UUID? = null,

    /** The email (or identifier) of the intended recipient. */
    @Column(nullable = true)
    var inviteeEmail: String? = null,

    /** Optional message or note attached to the invitation. */
    @Column(length = 512)
    var message: String? = null,

    /** When the invitation expires and becomes invalid. */
    @Column(nullable = false)
    var expiresAt: Instant,

    /** Current state of the invitation (active, used, expired, revoked, etc.). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: JourneyInviteStatus = JourneyInviteStatus.ACTIVE,

    /** When the invitation was created. */
    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)

/**
 * The lifecycle status of an invitation.
 */
enum class JourneyInviteStatus {
    ACTIVE,   // Can still be used
    USED,     // Already accepted by someone
    EXPIRED,  // Past its expiration time
    REVOKED   // Manually invalidated by the inviter or admin
}

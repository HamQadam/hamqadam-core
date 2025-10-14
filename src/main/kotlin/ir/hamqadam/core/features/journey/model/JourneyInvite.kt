package ir.hamqadam.core.features.journey.model

import jakarta.persistence.*
import java.time.Instant
import java.util.*

@Entity
@Table(name = "journey_invites")
class JourneyInvite(
    @Id
    val id: UUID = UUID.randomUUID(),
    // A unique, unguessable code for the invitation link.
    @Column(nullable = false, unique = true)
    val code: String =
        UUID
            .randomUUID()
            .toString()
            .replace("-", "")
            .substring(0, 16),
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    val journey: Journey,
    @Column(nullable = false)
    var expiresAt: Instant,
    @Column
    var inviteeEmail: String? = null,
    @Column(nullable = false)
    val createdAt: Instant = Instant.now(),
)

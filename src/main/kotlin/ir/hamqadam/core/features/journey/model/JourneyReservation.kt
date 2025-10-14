package ir.hamqadam.core.features.journey.model

import jakarta.persistence.*
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Entity
@Table(name = "journey_reservations")
class JourneyReservation(
    @Id
    val id: UUID = UUID.randomUUID(),

    // A unique, unguessable token given to the user to claim this reservation later.
    @Column(unique = true, nullable = false)
    val token: String = UUID.randomUUID().toString(),

    // We store all the necessary data to create the journey later.
    @Column(unique = true, nullable = false)
    var handle: String,

    @Column(nullable = false)
    var name: String,

    @Column(length = 1024)
    var description: String?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var path: JourneyPath,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var creatorRole: JourneyRole,

    // Reservations expire (e.g., after 24 hours) to keep the DB clean.
    @Column(nullable = false)
    val expiresAt: Instant = Instant.now().plus(1, ChronoUnit.DAYS),

    @Column(nullable = false)
    var isClaimed: Boolean = false // To prevent a token from being used twice.
)
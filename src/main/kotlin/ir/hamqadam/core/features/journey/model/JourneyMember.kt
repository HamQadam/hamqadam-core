package ir.hamqadam.core.features.journey.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "journey_members", uniqueConstraints = [UniqueConstraint(columnNames = ["user_id"])])
class JourneyMember(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    val journey: Journey,

    // Each user can only be a member of one journey. The unique constraint enforces this.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    val user: User,

    // The role of the user within this journey.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var role: JourneyRole,

    @Column(nullable = false, updatable = false)
    val joinedAt: Instant = Instant.now()
)

// The role defines the user's function or identity in the journey.
enum class JourneyRole {
    CREATOR, // The founder/admin of the journey
    BUILDER,
    DESIGNER,
    PROBLEM_SOLVER,
    EXPLORER,
    WRITER,
    PARTICIPANT
}
package ir.hamqadam.core.features.partnership.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.LocalDate

/**
 * Represents a commitment or task undertaken by a member.
 * This is the trigger for one or more allocations.
 *
 * @property id The unique identifier for the commitment.
 * @property member The member who made the commitment.
 * @property title A short title for the commitment (e.g., "Develop iOS App").
 * @property description A detailed description of what the commitment entails.
 * @property creationDate The date the commitment was recorded.
 * @property status The current status of the commitment.
 */
@Entity
data class Commitment(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    val member: User,

    val title: String,
    val description: String,
    val creationDate: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    var status: CommitmentStatus = CommitmentStatus.PENDING
)

enum class CommitmentStatus {
    PENDING, IN_PROGRESS, COMPLETED, FAILED
}
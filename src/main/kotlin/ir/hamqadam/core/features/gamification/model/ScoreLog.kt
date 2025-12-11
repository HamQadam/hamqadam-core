package ir.hamqadam.core.features.gamification.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "score_logs")
class ScoreLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    val points: Long, // e.g., +10 or -5

    val reason: String, // e.g., "TASK_COMPLETION"

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
)
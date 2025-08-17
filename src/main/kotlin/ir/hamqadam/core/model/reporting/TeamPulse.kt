package ir.hamqadam.core.model.reporting

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Sprint
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Captures periodic feedback from team members regarding mood and workload.
 */
@Entity
@Table(name = "team_pulses")
class TeamPulse(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id")
    val sprint: Sprint?,

    // "از ۱ تا ۵، چقدر از این هفته راضی بودی؟"
    val satisfactionRating: Int?, // Scale 1 to 5

    // "این هفته چقدر حس مفید بودن داشتی؟"
    val usefulnessRating: Int?, // Scale 1 to 5

    // "از ۱ تا ۵ چقدر حجم کار منطقی بود؟"
    val workloadRating: Int?, // Scale 1 to 5

    val comment: String?, // Optional space for textual feedback

    val createdAt: Instant = Instant.now()
)
package ir.hamqadam.core.model.gamification

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.AssignmentScope
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.UUID

/**
 * Stores a user's gamification points within a specific context or "scope".
 * This replaces a single, global `points` field on the User model, allowing for a more
 * nuanced gamification system.
 */
@Entity
@Table(
    name = "user_scores",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "scopeType", "scopeId"])]
)
class UserScore(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type", nullable = false)
    val scopeType: AssignmentScope, // PROJECT, TEAM, or SYSTEM for global points

    @Column(name = "scope_id", nullable = false)
    val scopeId: UUID, // The ID of the project or team. A special UUID can denote the SYSTEM scope.

    var points: Long = 0
)
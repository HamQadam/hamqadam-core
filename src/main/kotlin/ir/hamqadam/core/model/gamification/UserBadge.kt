package ir.hamqadam.core.model.gamification

import ir.hamqadam.core.model.gamification.Badge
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
import java.time.Instant
import java.util.UUID

/**
 * Join entity to award a badge to a user for an achievement in a specific scope.
 */
@Entity
@Table(name = "user_badges")
class UserBadge(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "badge_id", nullable = false)
    val badge: Badge,

    // Context in which the badge was awarded
    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type")
    val scopeType: AssignmentScope?, // PROJECT, TEAM, etc.

    @Column(name = "scope_id")
    val scopeId: UUID?, // ID of the project/team where the badge was earned

    val awardedAt: Instant = Instant.now()
)
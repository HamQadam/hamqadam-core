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
import java.time.Instant
import java.util.UUID

/**
 * [REFACTORED] Represents a "Kudos" or "Thank You" given from one user to another,
 * optionally within the context of a project or team.
 */
@Entity
@Table(name = "kudos")
class Kudos(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giver_id", nullable = false)
    val giver: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    val receiver: User,

    val message: String,

    // Optional context for the kudos
    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type")
    val scopeType: AssignmentScope?, // PROJECT, TEAM, etc.

    @Column(name = "scope_id")
    val scopeId: UUID?,

    val createdAt: Instant = Instant.now()
)
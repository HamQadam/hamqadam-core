package ir.hamqadam.core.features.rbac.model

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.model.AssignmentScope
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.UUID

/**
 * The core of the RBAC system. Assigns a role to a user for a specific scope.
 * This determines what a user can do within a certain context (system-wide, a team, or a project).
 */
@Entity
@Table(name = "role_assignments")
class RoleAssignment(
    @Id val id: UUID = UUID.randomUUID(),


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    val role: Role,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val scope: AssignmentScope, // SYSTEM, TEAM, PROJECT

    // The ID of the Team, Project, etc. Can be null for system-wide roles.
    val scopeId: UUID? = null,
)
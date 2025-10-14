// main.zip/kotlin/ir/hamqadam/core/model/identity/TeamMember.kt

package ir.hamqadam.core.features.identity.model

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * TeamMember is a first-class Entity representing the link between a User and a Team.
 *
 * It uses a single surrogate UUID primary key for simpler relationships,
 * while a unique constraint ensures a user cannot be in the same team twice.
 */
@Entity
@Table(name = "team_members", uniqueConstraints = [
    UniqueConstraint(columnNames = ["user_id", "team_id"])
])
class TeamMember(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    val team: Team,

    @Enumerated(EnumType.STRING)
    val statusInTeam: MemberStatus,

    val joinDate: Instant,

    @ElementCollection(fetch = FetchType.EAGER)
    // [FINAL FIX] This annotation now explicitly tells Hibernate to populate ALL
    // required columns in the 'team_member_roles' join table, matching the
    // database schema that is causing the errors.
    @CollectionTable(name = "team_member_roles", joinColumns = [
        JoinColumn(name = "team_member_id", referencedColumnName = "id"), // Main FK to this entity's ID
        JoinColumn(name = "user_id", referencedColumnName = "user_id"),   // Redundant FK for the user
        JoinColumn(name = "team_id", referencedColumnName = "team_id")    // Redundant FK for the team
    ])
    @Column(name = "role")
    var roles: MutableSet<String> = mutableSetOf()
) {
    // Standard equals/hashCode based on the single primary key
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as TeamMember
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}
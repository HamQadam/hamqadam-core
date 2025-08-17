package ir.hamqadam.core.model.identity

import jakarta.persistence.*
import java.io.Serializable
import java.time.Instant
import java.util.Objects
import java.util.UUID

/**
 * TeamMember is now a first-class Entity.
 * It represents the link between a User and a Team, defining their membership.
 *
 * It uses a composite primary key of user and team.
 */
@Entity
@Table(name = "team_members")
@IdClass(TeamMemberId::class) // Define the composite key class
class TeamMember(
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    val team: Team,

    @Enumerated(EnumType.STRING)
    val statusInTeam: MemberStatus,

    val joinDate: Instant,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "team_member_roles", joinColumns = [
        JoinColumn(name = "user_id", referencedColumnName = "user_id"),
        JoinColumn(name = "team_id", referencedColumnName = "team_id")
    ])
    @Column(name = "role")
    var roles: MutableSet<String> = mutableSetOf()
) {
    // Overriding equals and hashCode to handle composite keys correctly
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TeamMember) return false
        return user.id == other.user.id && team.id == other.team.id
    }

    override fun hashCode(): Int {
        return Objects.hash(user.id, team.id)
    }
}

// Composite key class
data class TeamMemberId(
    val user: UUID? = null,
    val team: UUID? = null
) : Serializable
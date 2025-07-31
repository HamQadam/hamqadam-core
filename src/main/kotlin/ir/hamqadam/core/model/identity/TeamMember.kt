package ir.hamqadam.core.model.identity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * TeamMember is now a first-class Entity.
 * It represents the link between a User and a Team, defining their membership.
 */
@Entity
@Table(name = "team_members")
class TeamMember(
    @Id
    val userId: UUID,

    // The User who is the member
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    // The Team this membership belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    val team: Team,

    @Enumerated(EnumType.STRING)
    var statusInTeam: MemberStatus,

    val joinDate: Instant,

    // **FIXED: @ElementCollection now works perfectly inside a proper Entity**
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "team_member_roles", joinColumns = [JoinColumn(name = "team_member_id")])
    @Column(name = "role")
    var roles: MutableSet<String> = mutableSetOf()

) // It now has its own ID from BaseEntity
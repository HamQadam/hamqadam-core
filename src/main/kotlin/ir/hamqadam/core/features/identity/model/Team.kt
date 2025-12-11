package ir.hamqadam.core.features.identity.model

import ir.hamqadam.core.share.model.I18nString
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.*

/**
 * Represents a team, a collaborative group of users.
 *
 * A team serves as a central hub for users to work together.
 *
 * Team-specific content, like an introduction, is managed via the `Post` entity,
 * where a Post's parent is set to this team. Membership is managed externally
 * through the `MembershipRequest` and `RoleAssignment` entities.
 */
@Entity
@Table(name = "teams")
class Team(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    var handle: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var name: I18nString,

    // For simplicity, we can use a list of members embedded as JSON
    // A separate TeamMember entity would be better for very large teams.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")

    // **FIXED: This is now a standard One-to-Many relationship**
    @OneToMany(mappedBy = "team", cascade = [CascadeType.ALL], orphanRemoval = true)
    val members: MutableList<TeamMember> = mutableListOf(),

    // *** NEW FIELD ADDED FOR ORGANIZATION ***
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    var organization: Organization? = null,

    var logoUrl: String? = null,

    @Enumerated(EnumType.STRING)
    val status: TeamStatus = TeamStatus.ACTIVE,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now(),
)

// data class TeamMember(
//    val userId: UUID,
//    var roles: List<String>, // e.g., ["ADMIN", "MEMBER"]
//    val joinDate: Instant,
//    var statusInTeam: MemberStatus = MemberStatus.ACTIVE
// )
enum class TeamStatus { ACTIVE, ARCHIVED, DISBANDED }

enum class MemberStatus { INVITED, ACTIVE, INACTIVE }

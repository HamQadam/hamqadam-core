package ir.hamqadam.core.model.identity

import ir.hamqadam.core.model.shared.I18nString
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * Represents a user account in the system.
 *
 * This entity stores core user profile information, authentication credentials,
 * and personal settings. Relationships like team memberships and project roles are
 * managed through the `RoleAssignment` entity for a clean, centralized RBAC system.
 *
 * @property id The unique identifier (UUID) for the user.
 * @property fullName The internationalized full name of the user, stored in a jsonb column.
 */
@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true)
    val telegramId: String?,

    @Column(unique = true)
    val email: String?,

    var passwordHash: String? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var fullName: I18nString,

    var profilePictureUrl: String? = null,


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var bio: I18nString?,

    @Enumerated(EnumType.STRING)
    var accountStatus: AccountStatus = AccountStatus.PENDING_VERIFICATION,

    // Storing a list of simple strings in a jsonb array
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var skills: List<String>?,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now(),

    var lastLoginAt: Instant? = null
)

enum class AccountStatus {
    ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
}
package ir.hamqadam.core.features.identity.model

import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.share.model.I18nString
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
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true)
    var telegramId: String? = null,

    @Column(unique = true)
    val email: String? = null,

    @Column(unique = true)
    val phoneNumber: String? = null,

    var passwordHash: String? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var fullName: I18nString,

    var profilePictureUrl: String? = null,


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var bio: I18nString? = null,

    @Enumerated(EnumType.STRING)
    var accountStatus: AccountStatus = AccountStatus.PENDING_VERIFICATION,

    @Enumerated(EnumType.STRING)
    var authProvider: AuthProvider? = AuthProvider.LOCAL,

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @Column(name = "linked_provider")
    var linkedProviders: MutableSet<AuthProvider> = mutableSetOf(),

    var providerId: String? = null,

    // Storing a list of simple strings in a jsonb array
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var skills: List<String>? = null,

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = [CascadeType.ALL], orphanRemoval = true)
    var roleAssignments: MutableSet<RoleAssignment> = mutableSetOf(),

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now(),

    var lastLoginAt: Instant? = null
)

enum class AccountStatus {
    ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
}

/**
 * Enum for different OAuth2 providers.
 * NOTE: Ensure your User entity has a field `authProvider: AuthProvider?`
 */
enum class AuthProvider {
    LOCAL,
    GOOGLE,
    GITHUB,
    LINKEDIN
}
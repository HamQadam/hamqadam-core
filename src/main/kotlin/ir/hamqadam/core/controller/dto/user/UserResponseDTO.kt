package ir.hamqadam.core.controller.dto.user

import ir.hamqadam.core.model.identity.AccountStatus
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
import java.time.Instant

// A DTO to safely expose user data
data class UserResponseDTO(
    val id: String,
    val fullName: I18nString,
    val email: String?, // Nullable for privacy
    val bio: I18nString?,
    val skills: List<String>?,
    val accountStatus: AccountStatus,
    val createdAt: Instant,
) {
    constructor(user: User) : this(
        id = user.id.toString(),
        fullName = user.fullName,
        email = user.email,
        bio = user.bio,
        skills = user.skills,
        accountStatus = user.accountStatus,
        createdAt = user.createdAt,
    )
}

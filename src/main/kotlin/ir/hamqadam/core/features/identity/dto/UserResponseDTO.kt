package ir.hamqadam.core.features.identity.dto

import ir.hamqadam.core.features.identity.model.AccountStatus
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.model.I18nString
import java.time.Instant

// A DTO to safely expose user data
data class UserResponseDTO(
    val id: String,
    val fullName: I18nString,
    val email: String?, // Nullable for privacy
    val bio: I18nString?,
    val skills: List<String>?,
    val accountStatus: AccountStatus,
    val profilePictureUrl: String?,
    val createdAt: Instant,
) {
    constructor(user: User) : this(
        id = user.id.toString(),
        fullName = user.fullName,
        email = user.email,
        bio = user.bio,
        skills = user.skills,
        accountStatus = user.accountStatus,
        profilePictureUrl = user.profilePictureUrl,
        createdAt = user.createdAt,
    )
}

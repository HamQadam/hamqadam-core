package ir.hamqadam.core.dto.identity

import ir.hamqadam.core.model.shared.I18nString

data class UserProfileUpdateRequestDTO(
    val fullName: I18nString?,
    val bio: I18nString?,
    val skills: List<String>?,
    val profilePictureUrl: String?,
)
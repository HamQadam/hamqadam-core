package ir.hamqadam.core.features.identity.dto

import ir.hamqadam.core.share.model.I18nString


data class UserProfileUpdateRequestDTO(
    val fullName: I18nString?,
    val bio: I18nString?,
    val skills: List<String>?,
    val profilePictureUrl: String?,
)
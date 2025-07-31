package ir.hamqadam.core.controller.dto.user

data class UserProfileUpdateRequestDTO(
    val fullName: ir.hamqadam.core.model.shared.I18nString?,
    val bio: ir.hamqadam.core.model.shared.I18nString?,
    val skills: List<String>?
)
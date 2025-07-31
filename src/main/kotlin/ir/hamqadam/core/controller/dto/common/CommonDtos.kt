package ir.hamqadam.core.controller.dto.common
import ir.hamqadam.core.model.shared.I18nString

data class UserSummaryDTO(
    val id: String,
    val fullName: I18nString,
    val profilePictureUrl: String?
)
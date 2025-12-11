package ir.hamqadam.core.features.workflow.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

data class ProjectCreationRequest(
    @field:Valid
    @field:NotNull
    val name: I18nString,
    @field:Valid
    @field:NotNull
    val description: I18nString,

    // [NEW]
    val colorCode: String? = null,
    val deadline: Instant? = null
)

data class ProjectUpdateRequest(
    @field:Valid
    val name: I18nString?,
    @field:Valid
    val description: I18nString?,
    val colorCode: String?,
    val deadline: Instant?,
    val logoUrl: String?
)

data class ProjectResponseDTO(
    val id: UUID,
    val name: I18nString,
    val descriptivePostId: UUID,
    val status: String,

    // [NEW]
    val colorCode: String?,
    val logoUrl: String?,
    val deadline: Instant?,

    val creator: UserSummaryDTO,
    val createdAt: Instant,
    val updatedAt: Instant,
)

package ir.hamqadam.core.dto.workflow

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.shared.I18nString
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
)

data class ProjectUpdateRequest(
    @field:Valid
    val name: I18nString?,
    @field:Valid
    val description: I18nString?,
)

data class ProjectResponseDTO(
    val id: UUID,
    val name: I18nString,
    val descriptivePostId: UUID,
    val status: String,
    val creator: UserSummaryDTO,
    val createdAt: Instant,
    val updatedAt: Instant,
)

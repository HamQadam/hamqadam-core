package ir.hamqadam.core.features.workflow.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.workflow.model.TaskStatus
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

// --- Task DTOs ---

data class TaskCreationRequest(
    @field:Valid
    @field:NotNull
    val title: I18nString,
    @field:NotNull
    val projectId: UUID,
    val assigneeId: UUID?,
)

data class TaskUpdateRequest(
    @field:Valid
    val title: I18nString?,
    val status: TaskStatus?,
    val assigneeId: UUID?,
)

data class TaskResponseDTO(
    val id: UUID,
    val title: I18nString,
    val status: TaskStatus,
    val project: ProjectSummaryDTO,
    val assignee: UserSummaryDTO?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

// A summary DTO for embedding project info in other DTOs
data class ProjectSummaryDTO(
    val id: UUID,
    val name: I18nString,
)

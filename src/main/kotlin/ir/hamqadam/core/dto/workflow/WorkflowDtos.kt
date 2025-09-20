package ir.hamqadam.core.dto.workflow

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.model.workflow.TaskStatus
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

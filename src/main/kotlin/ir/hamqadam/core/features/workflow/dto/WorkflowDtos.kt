package ir.hamqadam.core.features.workflow.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.workflow.model.TaskPriority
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

    // [NEW]
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val tags: List<String> = emptyList(),
    val estimatedMinutes: Int? = null,
    val dueDate: Instant? = null
)

data class TaskUpdateRequest(
    @field:Valid
    val title: I18nString?,
    val description: String?,
    val status: TaskStatus?,
    val priority: TaskPriority?,
    val assigneeId: UUID?,
    val tags: List<String>?,
    val loggedMinutes: Int?, // Add to existing
    val orderIndex: Int?
)

data class TaskResponseDTO(
    val id: UUID,
    val title: I18nString,
    val description: String?,
    val status: TaskStatus,
    val priority: TaskPriority, // [NEW]
    val project: ProjectSummaryDTO,
    val assignee: UserSummaryDTO?,
    val tags: List<String>, // [NEW]
    val estimatedMinutes: Int?,
    val isFocusForToday: Boolean, // [NEW]
    val loggedMinutes: Int,
    val dueDate: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

// A summary DTO for embedding project info in other DTOs
data class ProjectSummaryDTO(
    val id: UUID,
    val name: I18nString,
)

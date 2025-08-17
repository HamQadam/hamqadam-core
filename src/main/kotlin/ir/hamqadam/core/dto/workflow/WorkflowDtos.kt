package ir.hamqadam.core.dto.workflow

import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.model.workflow.TimelineVisibility
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

// --- Timeline DTOs ---
data class TimelineCreationRequest(
    @field:NotBlank val name: String,
    val description: String?,
    @field:NotNull val ownerId: UUID,
    @field:NotBlank val ownerType: String,
    val visibility: TimelineVisibility = TimelineVisibility.PRIVATE
)

data class TimelineDto(
    val id: UUID,
    val name: String,
    val description: String?,
    val ownerId: UUID,
    val ownerType: String,
    val visibility: TimelineVisibility,
    val createdAt: Instant
)

data class AddTimelineEntryRequest(
    @field:NotNull val timelineId: UUID,
    @field:NotBlank val entryEntityType: String,
    @field:NotNull val entryEntityId: UUID
)

data class TimelineEntryDto(
    val id: UUID,
    val entryEntityType: String,
    val entryEntityId: UUID,
    val titleOverride: String?,
    val startTime: Instant
)

// A simple DTO for task creation
data class TaskCreationRequest(val title: I18nString, val projectId: UUID, val assigneeId: UUID?)

package ir.hamqadam.core.features.reporting.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.time.LocalDate
import java.util.*

// --- Worklog DTOs ---

data class WorklogSubmissionRequest(
    @field:NotNull
    val projectId: UUID?, // Can be optional if it's a general report
    @field:NotBlank
    val content: String,
    @field:NotNull
    val logDate: LocalDate,
)

data class WorklogResponseDTO(
    val id: UUID,
    val user: UserSummaryDTO,
    val projectId: UUID?,
    val content: String,
    val logDate: LocalDate,
    val createdAt: Instant,
)

// --- Team Pulse DTOs ---

data class TeamPulseSubmissionRequest(
    @field:NotNull
    val sprintId: UUID?, // Can be linked to a specific sprint
    @field:Min(1) @field:Max(5)
    val satisfactionRating: Int?,
    @field:Min(1) @field:Max(5)
    val usefulnessRating: Int?,
    @field:Min(1) @field:Max(5)
    val workloadRating: Int?,
    val comment: String?,
)

data class TeamPulseResponseDTO(
    val id: UUID,
    val user: UserSummaryDTO,
    val sprintId: UUID?,
    val satisfactionRating: Int?,
    val usefulnessRating: Int?,
    val workloadRating: Int?,
    val comment: String?,
    val createdAt: Instant,
)

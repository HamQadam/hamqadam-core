package ir.hamqadam.core.features.reporting.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.reporting.dto.TeamPulseResponseDTO
import ir.hamqadam.core.features.reporting.dto.TeamPulseSubmissionRequest
import ir.hamqadam.core.features.reporting.dto.WorklogResponseDTO
import ir.hamqadam.core.features.reporting.dto.WorklogSubmissionRequest
import ir.hamqadam.core.features.reporting.model.TeamPulse
import ir.hamqadam.core.features.reporting.model.WorkLog
import ir.hamqadam.core.features.reporting.service.ReportingService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/reporting")
@Tag(name = "Reporting", description = "Endpoints for submitting worklogs and team pulse feedback.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()") // All endpoints here require an authenticated user
class ReportingController(
    private val reportingService: ReportingService,
    private val userService: UserService,
) {
    @PostMapping("/worklogs")
    @Operation(summary = "Submit a daily worklog")
    fun submitWorklog(
        @Valid @RequestBody request: WorklogSubmissionRequest,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<WorklogResponseDTO>> {
        val user =
            userService.findByEmail(userDetails.username)
                ?: throw UnauthorizedException("auth.user.notFound")
        val worklog = reportingService.submitWorklog(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(worklog.toDto()))
    }

    @PostMapping("/team-pulses")
    @Operation(summary = "Submit a team pulse feedback")
    fun submitTeamPulse(
        @Valid @RequestBody request: TeamPulseSubmissionRequest,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<TeamPulseResponseDTO>> {
        val user =
            userService.findByEmail(userDetails.username)
                ?: throw UnauthorizedException("auth.user.notFound")
        val teamPulse = reportingService.submitTeamPulse(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(teamPulse.toDto()))
    }

    // --- Helper DTO Mappers ---
    // TODO(WHY IS THERE LOGIC HERE)
    private fun WorkLog.toDto(): WorklogResponseDTO =
        WorklogResponseDTO(
            id = this.id,
            user = this.user.toSummaryDTO(),
            projectId = this.project?.id,
            content = this.content,
            logDate = this.logDate,
            createdAt = this.createdAt,
        )

    private fun TeamPulse.toDto(): TeamPulseResponseDTO =
        TeamPulseResponseDTO(
            id = this.id,
            user = this.user.toSummaryDTO(),
            sprintId = this.sprint?.id,
            satisfactionRating = this.satisfactionRating,
            usefulnessRating = this.usefulnessRating,
            workloadRating = this.workloadRating,
            comment = this.comment,
            createdAt = this.createdAt,
        )
}
package ir.hamqadam.core.controller.reporting

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.reporting.TeamPulseSubmissionRequest
import ir.hamqadam.core.dto.reporting.TeamPulseResponseDTO
import ir.hamqadam.core.dto.reporting.WorklogSubmissionRequest
import ir.hamqadam.core.dto.reporting.WorklogResponseDTO
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.model.reporting.TeamPulse
import ir.hamqadam.core.model.reporting.WorkLog
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.service.reporting.ReportingService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/reporting")
@Tag(name = "Reporting", description = "Endpoints for submitting worklogs and team pulse feedback.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()") // All endpoints here require an authenticated user
class ReportingController(
    private val reportingService: ReportingService,
    private val userService: UserService
) {

    @PostMapping("/worklogs")
    @Operation(summary = "Submit a daily worklog")
    fun submitWorklog(
        @Valid @RequestBody request: WorklogSubmissionRequest,
    ): ResponseEntity<ApiResponse<WorklogResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val worklog = reportingService.submitWorklog(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(worklog.toDto()))
    }

    @PostMapping("/team-pulses")
    @Operation(summary = "Submit a team pulse feedback")
    fun submitTeamPulse(
        @Valid @RequestBody request: TeamPulseSubmissionRequest,
    ): ResponseEntity<ApiResponse<TeamPulseResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val teamPulse = reportingService.submitTeamPulse(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(teamPulse.toDto()))
    }

    // --- Helper DTO Mappers ---
    private fun WorkLog.toDto(): WorklogResponseDTO {
        return WorklogResponseDTO(
            id = this.id,
            user = this.user.toSummaryDTO(),
            projectId = this.project?.id,
            content = this.content,
            logDate = this.logDate,
            createdAt = this.createdAt
        )
    }

    private fun TeamPulse.toDto(): TeamPulseResponseDTO {
        return TeamPulseResponseDTO(
            id = this.id,
            user = this.user.toSummaryDTO(),
            sprintId = this.sprint?.id,
            satisfactionRating = this.satisfactionRating,
            usefulnessRating = this.usefulnessRating,
            workloadRating = this.workloadRating,
            comment = this.comment,
            createdAt = this.createdAt
        )
    }
}
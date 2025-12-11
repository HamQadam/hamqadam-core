/**
 * @file src/main/kotlin/ir/hamqadam/core/features/reporting/controller/AnalyticsController.kt
 */
package ir.hamqadam.core.features.reporting.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.reporting.dto.ProjectAnalyticsDTO
import ir.hamqadam.core.features.reporting.dto.TeamPerformanceDTO
import ir.hamqadam.core.features.reporting.service.AnalyticsService
import ir.hamqadam.core.features.workflow.service.ProjectService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics", description = "Endpoints for retrieving system reports and stats.")
@SecurityRequirement(name = "bearerAuth")
class AnalyticsController(
    private val analyticsService: AnalyticsService,
    private val userService: UserService
) {

    @GetMapping("/projects/{projectId}")
    @PreAuthorize("hasAuthority('project:read')") // Or specific analytics permission
    @Operation(summary = "Get analytics for a specific project")
    fun getProjectAnalytics(@PathVariable projectId: UUID): ResponseEntity<ApiResponse<ProjectAnalyticsDTO>> {
        val stats = analyticsService.getProjectAnalytics(projectId)
        return ResponseEntity.ok(ApiResponse.success(stats))
    }

    @GetMapping("/teams/{teamId}")
    @PreAuthorize("@teamSecurityService.isTeamAdmin(#teamId, principal.username)")
    @Operation(summary = "Get performance metrics for a team")
    fun getTeamPerformance(@PathVariable teamId: UUID): ResponseEntity<ApiResponse<TeamPerformanceDTO>> {
        val stats = analyticsService.getTeamPerformance(teamId)
        return ResponseEntity.ok(ApiResponse.success(stats))
    }

    @GetMapping("/history/tasks")
    @PreAuthorize("isAuthenticated()")
    fun getTaskHistory(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<Map<String, Int>>> {
        val user =
            userService.findByEmail(userDetails.username)
                ?: throw UnauthorizedException("auth.user.notFound")
        val history = analyticsService.getTaskCompletionHistory(user.id)
        return ResponseEntity.ok(ApiResponse.success(history))
    }
}
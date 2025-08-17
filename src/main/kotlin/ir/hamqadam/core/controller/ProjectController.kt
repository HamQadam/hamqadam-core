package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.common.ApiResponse
import ir.hamqadam.core.controller.dto.project.ProjectCreationRequest
import ir.hamqadam.core.controller.dto.project.ProjectResponseDTO
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toResponseDTO // FIXED: Import was missing
import ir.hamqadam.core.mapper.toSummaryDTO // FIXED: Import was missing
import ir.hamqadam.core.service.ProjectService
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/v1/projects")
class ProjectController(
    private val projectService: ProjectService,
    private val userService: UserService,
) {
    @PostMapping
    @PreAuthorize("hasAuthority('project:create')")
    fun createProject(
        @Valid @RequestBody request: ProjectCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<ProjectResponseDTO>> {
        val creator = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("User not found.")

        val newProject = projectService.createProject(request, creator)
        val responseDto = newProject.toResponseDTO(creator.toSummaryDTO())

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(responseDto))
    }

    @GetMapping("/{id}")
    fun getProjectById(
        @PathVariable id: UUID,
    ): ResponseEntity<ApiResponse<ProjectResponseDTO>> {
        val project = projectService.findById(id)
        val creator = project.descriptivePost.author
        val responseDto = project.toResponseDTO(creator.toSummaryDTO())

        return ResponseEntity.ok(ApiResponse.success(responseDto))
    }
}
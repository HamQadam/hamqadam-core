package ir.hamqadam.core.controller
import ir.hamqadam.core.controller.dto.project.ProjectCreationRequest
import ir.hamqadam.core.controller.dto.project.ProjectResponseDTO
import ir.hamqadam.core.model.workflow.Project
import ir.hamqadam.core.service.ProjectService
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

import ir.hamqadam.core.mapper.toResponseDTO // Import the extension function
import ir.hamqadam.core.mapper.toSummaryDTO // Import the extension function

@RestController
@RequestMapping("/api/v1/projects")
class ProjectController(
    private val projectService: ProjectService,
    private val userService: UserService
) {
    @PostMapping
    @PreAuthorize("hasAuthority('project:create')")
    fun createProject(
        @Valid @RequestBody request: ProjectCreationRequest,
        @AuthenticationPrincipal userDetails: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<ProjectResponseDTO> {
        val creator = userService.findByEmail(userDetails.username).get()
        val newProject = projectService.createProject(request, creator)
        // Now this will work correctly by using the mapper
        return ResponseEntity(newProject.toResponseDTO(creator.toSummaryDTO()), HttpStatus.CREATED)
    }

    @GetMapping("/{id}")
    fun getProjectById(@PathVariable id: UUID): ResponseEntity<ProjectResponseDTO> {
        val project = projectService.findById(id)
        // The author of the descriptive post is the project creator
        val creator = project.descriptivePost.author
        return ResponseEntity.ok(project.toResponseDTO(creator.toSummaryDTO()))
    }

    // Remove the private toResponseDTO method from here, as it's now in Mappers.kt
}
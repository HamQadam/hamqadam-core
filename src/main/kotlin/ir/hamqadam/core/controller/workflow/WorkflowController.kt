package ir.hamqadam.core.controller.workflow

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.workflow.ProjectCreationRequest
import ir.hamqadam.core.dto.workflow.ProjectResponseDTO
import ir.hamqadam.core.dto.workflow.AddTimelineEntryRequest
import ir.hamqadam.core.dto.workflow.TaskCreationRequest
import ir.hamqadam.core.dto.workflow.TimelineCreationRequest
import ir.hamqadam.core.dto.workflow.TimelineDto
import ir.hamqadam.core.dto.workflow.TimelineEntryDto
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.service.workflow.ProjectService
import ir.hamqadam.core.service.workflow.TaskService
import ir.hamqadam.core.service.workflow.TimelineService
import ir.hamqadam.core.service.auth.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/workflow")
class WorkflowController(
    private val timelineService: TimelineService,
    private val userService: UserService,
    private val projectService: ProjectService,
    private val taskService: TaskService
) {
    // --- TIMELINE Endpoints ---
    @PostMapping("/timelines")
    @PreAuthorize("isAuthenticated()")
    fun createTimeline(@Valid @RequestBody request: TimelineCreationRequest): ResponseEntity<ApiResponse<TimelineDto>> {
        // In a real app, you would convert request to a Timeline entity
        // For now, let's assume a direct mapping or a service method
        // val timeline = timelineService.create(timelineEntity)
        // return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(timeline.toDto()))
        TODO("Implementation pending")
    }

    @PostMapping("/timelines/entries")
    @PreAuthorize("isAuthenticated()")
    fun addTimelineEntry(@Valid @RequestBody request: AddTimelineEntryRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<TimelineEntryDto>> {
        val user = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        val entry = timelineService.addEntryToTimeline(request.timelineId, request.entryEntityType, request.entryEntityId, user)
        // return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(entry.toDto()))
        TODO("Implementation pending")
    }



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
            .body(ApiResponse.Companion.success(responseDto))
    }

    @GetMapping("/{id}")
    fun getProjectById(
        @PathVariable id: UUID,
    ): ResponseEntity<ApiResponse<ProjectResponseDTO>> {
        val project = projectService.findById(id)
        val creator = project.descriptivePost.author
        val responseDto = project.toResponseDTO(creator.toSummaryDTO())

        return ResponseEntity.ok(ApiResponse.Companion.success(responseDto))
    }

    @PostMapping
    fun createTask(@RequestBody request: TaskCreationRequest): ResponseEntity<ApiResponse<*>> {
        val task = taskService.createTask(request.title, request.projectId, request.assigneeId)
        // In a real app, map to TaskResponseDTO
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.Companion.success(task))
    }

    @GetMapping("/{id}")
    fun getTaskById(@PathVariable id: UUID): ResponseEntity<ApiResponse<*>> {
        val task = taskService.findTaskById(id)
        return ResponseEntity.ok(ApiResponse.Companion.success(task))
    }
}
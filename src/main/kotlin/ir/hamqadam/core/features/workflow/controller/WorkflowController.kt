package ir.hamqadam.core.features.workflow.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.workflow.dto.ProjectCreationRequest
import ir.hamqadam.core.features.workflow.dto.ProjectResponseDTO
import ir.hamqadam.core.features.workflow.dto.ProjectSummaryDTO
import ir.hamqadam.core.features.workflow.dto.TaskCreationRequest
import ir.hamqadam.core.features.workflow.dto.TaskResponseDTO
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import ir.hamqadam.core.features.workflow.service.ProjectService
import ir.hamqadam.core.features.workflow.service.TaskService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/workflow")
@Tag(name = "Workflow", description = "Endpoints for managing projects and tasks.")
@SecurityRequirement(name = "bearerAuth")
class WorkflowController(
    private val userService: UserService,
    private val projectService: ProjectService,
    private val taskService: TaskService,
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository
) {
    // --- PROJECT Endpoints ---

    @PostMapping("/projects")
    @PreAuthorize("hasAuthority('project:create')")
    @Operation(summary = "Create a new project")
    fun createProject(
        @Valid @RequestBody request: ProjectCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<ProjectResponseDTO>> {
        val creator = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val newProject = projectService.createProject(request, creator)
        val responseDto = ProjectResponseDTO(
            id = newProject.id,
            name = newProject.name,
            descriptivePostId = newProject.descriptivePost.id,
            status = newProject.status.name,
            creator = creator.toSummaryDTO(),
            colorCode = newProject.colorCode,
            logoUrl = newProject.logoUrl,
            deadline = newProject.deadline,
            createdAt = newProject.createdAt,
            updatedAt = newProject.updatedAt
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(responseDto))
    }

    @GetMapping("/projects/{id}")
    @PreAuthorize("hasAuthority('project:read')")
    @Operation(summary = "Get a project by its ID")
    fun getProjectById(@PathVariable id: UUID): ResponseEntity<ApiResponse<ProjectResponseDTO>> {
        val project = projectService.findById(id)
        val creator = project.descriptivePost.author
        val responseDto = ProjectResponseDTO(
            id = project.id,
            name = project.name,
            descriptivePostId = project.descriptivePost.id,
            status = project.status.name,
            creator = creator.toSummaryDTO(),
            colorCode = project.colorCode,
            logoUrl = project.logoUrl,
            deadline = project.deadline,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt
        )
        return ResponseEntity.ok(ApiResponse.success(responseDto))
    }

    @GetMapping("/projects")
    @PreAuthorize("hasAuthority('project:read')")
    @Operation(summary = "List user's projects")
    @Transactional(readOnly = true)
    fun listProjects(pageable: Pageable, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<Page<ProjectResponseDTO>>> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val projectsPage = projectRepository.findAllByOwnerId(user.id, pageable).map {
            val creator = it.descriptivePost.author
            ProjectResponseDTO(
                id = it.id,
                name = it.name,
                descriptivePostId = it.descriptivePost.id,
                status = it.status.name,
                creator = creator.toSummaryDTO(),
                colorCode = it.colorCode,
                logoUrl = it.logoUrl,
                deadline = it.deadline,
                createdAt = it.createdAt,
                updatedAt = it.updatedAt
            )
        }
        return ResponseEntity.ok(ApiResponse.success(projectsPage))
    }

    // --- TASK Endpoints ---

    @PostMapping("/tasks")
    @PreAuthorize("@projectSecurityService.canManageProject(#request.projectId, principal.username)")
    @Operation(summary = "Create a new task in a project")
    fun createTask(
        @Valid @RequestBody request: TaskCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<TaskResponseDTO>> {
        val creator = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val task = taskService.createTask(request, creator)
        val response = TaskResponseDTO(
            id = task.id,
            title = task.title,
            status = task.status,
            project = ProjectSummaryDTO(task.project.id, task.project.name),
            assignee = task.assignee?.toSummaryDTO(),
            description = task.description,
            priority = task.priority,
            tags = task.tags,
            estimatedMinutes = task.estimatedMinutes,
            isFocusForToday = task.isFocusForToday,
            loggedMinutes = task.loggedMinutes,
            dueDate = task.dueDate,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @GetMapping("/tasks/{id}")
    @PreAuthorize("isAuthenticated()") // In a real scenario, check if user is a member of the task's project
    @Operation(summary = "Get a task by its ID")
    fun getTaskById(@PathVariable id: UUID): ResponseEntity<ApiResponse<TaskResponseDTO>> {
        val task = taskService.findById(id)
        val response = TaskResponseDTO(
            id = task.id,
            title = task.title,
            status = task.status,
            project = ProjectSummaryDTO(task.project.id, task.project.name),
            assignee = task.assignee?.toSummaryDTO(),
            createdAt = task.createdAt,
            description = task.description,
            priority = task.priority,
            tags = task.tags,
            estimatedMinutes = task.estimatedMinutes,
            isFocusForToday = task.isFocusForToday,
            loggedMinutes = task.loggedMinutes,
            dueDate = task.dueDate,
            updatedAt = task.updatedAt
        )
        return ResponseEntity.ok(ApiResponse.success(response))
    }


    @GetMapping("/tasks")
    @PreAuthorize("hasAuthority('project:read')")
    @Operation(summary = "List user's tasks")
    @Transactional(readOnly = true)
    fun listTasks(pageable: Pageable, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<Page<TaskResponseDTO>>> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val projectsPage = taskRepository.findAllByAssignee_Id(user.id, pageable).map {
            TaskResponseDTO(
                id = it.id,
                title = it.title,
                status = it.status,
                project = ProjectSummaryDTO(it.project.id, it.project.name),
                assignee = it.assignee?.toSummaryDTO(),
                description = it.description,
                priority = it.priority,
                tags = it.tags,
                estimatedMinutes = it.estimatedMinutes,
                isFocusForToday = it.isFocusForToday,
                loggedMinutes = it.loggedMinutes,
                dueDate = it.dueDate,
                createdAt = it.createdAt,
                updatedAt = it.updatedAt
            )
        }
        return ResponseEntity.ok(ApiResponse.success(projectsPage))
    }
}
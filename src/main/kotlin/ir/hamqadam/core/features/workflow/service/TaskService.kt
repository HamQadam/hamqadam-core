package ir.hamqadam.core.features.workflow.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.workflow.dto.TaskCreationRequest
import ir.hamqadam.core.features.workflow.dto.TaskUpdateRequest
import ir.hamqadam.core.features.workflow.model.Task
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class TaskService(
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService
) {
    /**
     * Creates a new task within a project and notifies the assignee.
     * @param request DTO containing task details.
     * @param creator The user creating the task.
     * @return The newly created Task entity.
     */
    fun createTask(request: TaskCreationRequest, creator: User): Task {
        val project = projectRepository.findById(request.projectId)
            .orElseThrow { ResourceNotFoundException("Project", "id", request.projectId) }

        val assignee = request.assigneeId?.let {
            userRepository.findById(it)
                .orElseThrow { ResourceNotFoundException("User", "id", it) }
        }

        val task = Task(
            title = request.title,
            project = project,
            assignee = assignee
        )
        val savedTask = taskRepository.save(task)

        // Notify assignee if they exist
        assignee?.let {
            val notificationMessage = localeService.getI18nMessage(
                "notification.task.assigned", // New key in properties file
                request.title,
                creator.fullName
            )
            notificationManager.notifyUser(it, notificationMessage, "/tasks/${savedTask.id}")
        }
        return savedTask
    }

    /**
     * Updates an existing task (e.g., changes its title, status, or assignee).
     * @param taskId The ID of the task to update.
     * @param request DTO with new information.
     * @return The updated Task entity.
     */
    fun updateTask(taskId: UUID, request: TaskUpdateRequest): Task {
        val task = findById(taskId)
        request.title?.let { task.title = it }
        request.status?.let { task.status = it }
        request.assigneeId?.let {
            task.assignee = userRepository.findById(it)
                .orElseThrow { ResourceNotFoundException("User", "id", it) }
        }
        task.updatedAt = Instant.now()
        return taskRepository.save(task)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Task =
        taskRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Task", "id", id) }
}
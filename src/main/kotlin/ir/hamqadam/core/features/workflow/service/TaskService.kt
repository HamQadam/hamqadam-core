package ir.hamqadam.core.features.workflow.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.event.TaskCompletedEvent
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.workflow.dto.TaskCreationRequest
import ir.hamqadam.core.features.workflow.dto.TaskUpdateRequest
import ir.hamqadam.core.features.workflow.model.Task
import ir.hamqadam.core.features.workflow.model.TaskStatus
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import org.springframework.context.ApplicationEventPublisher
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
    private val localeService: LocaleService,
    private val eventPublisher: ApplicationEventPublisher
) {

    fun createTask(request: TaskCreationRequest, creator: User): Task {
        val project = projectRepository.findById(request.projectId)
            .orElseThrow { ResourceNotFoundException("Project", "id", request.projectId) }

        val assignee = request.assigneeId?.let {
            userRepository.findById(it)
                .orElseThrow { ResourceNotFoundException("User", "id", it) }
        }

        val task = Task(
            title = request.title,
            description = request.description, // [NEW]
            project = project,
            assignee = assignee,
            priority = request.priority, // [NEW]
            tags = request.tags.toMutableList(), // [NEW]
            estimatedMinutes = request.estimatedMinutes, // [NEW]
            dueDate = request.dueDate // [NEW]
        )
        val savedTask = taskRepository.save(task)

        assignee?.let {
            val notificationMessage = localeService.getI18nMessage(
                "notification.task.assigned",
                request.title,
                creator.fullName
            )
            notificationManager.notifyUser(it, notificationMessage, "/tasks/${savedTask.id}")
        }
        return savedTask
    }

    fun updateTask(taskId: UUID, request: TaskUpdateRequest): Task {
        val task = findById(taskId)
        val oldStatus = task.status

        // Update basic fields if provided
        request.title?.let { task.title = it }
        request.description?.let { task.description = it } // [NEW]
        request.status?.let { task.status = it }
        request.priority?.let { task.priority = it } // [NEW]

        // Update Tags if provided
        request.tags?.let {
            task.tags.clear()
            task.tags.addAll(it)
        }

        // Update Assignee
        if (request.assigneeId != null) { // Check for explicit change request logic if needed (e.g. nullable DTO field vs null value)
            // Simple logic: if field is present in JSON (requires more complex DTO handling or assuming non-null for update)
            // Here assuming standard non-null check from DTO
            task.assignee = userRepository.findById(request.assigneeId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.assigneeId) }
        }

        // Update Time Tracking
        request.loggedMinutes?.let { task.loggedMinutes += it } // Add to existing or replace? Usually add. Let's replace for simple CRUD or handle logic.
        // Assuming 'loggedMinutes' in request is the NEW TOTAL. If you want "add time", you need a separate endpoint or logic.
        // Let's assume replace for generic update.
        request.loggedMinutes?.let { task.loggedMinutes = it }

        // Update Kanban Order
        request.orderIndex?.let { task.orderIndex = it }

        task.updatedAt = Instant.now()

        val updatedTask = taskRepository.save(task)

        // **INTEGRATION POINT**: If task is done, publish event
        if (oldStatus != TaskStatus.DONE && updatedTask.status == TaskStatus.DONE) {
            updatedTask.assignee?.let { user ->
                eventPublisher.publishEvent(TaskCompletedEvent(user, updatedTask.id))
            }
        }

        return updatedTask
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Task =
        taskRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Task", "id", id) }
}
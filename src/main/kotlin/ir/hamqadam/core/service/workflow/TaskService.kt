package ir.hamqadam.core.service.workflow

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.model.workflow.Task
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.repository.workflow.ProjectRepository
import ir.hamqadam.core.repository.workflow.TaskRepository
import ir.hamqadam.core.service.notification.NotificationManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class TaskService(
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager
) {
    fun createTask(title: I18nString, projectId: UUID, assigneeId: UUID?): Task {
        val project = projectRepository.findById(projectId)
            .orElseThrow { ResourceNotFoundException("Project", "id", projectId) }

        val assignee = assigneeId?.let {
            userRepository.findById(it)
                .orElseThrow { ResourceNotFoundException("User", "id", it) }
        }

        val task = Task(
            title = title,
            project = project,
            assignee = assignee
        )

        val savedTask = taskRepository.save(task)

        // Notify assignee if they exist
        assignee?.let {
            val notificationMessage = I18nString(
                en = "A new task '${title.en}' has been assigned to you.",
                fa = "وظیفه جدید '${title.fa}' به شما محول شد.",
                ar = null
            )
            notificationManager.notifyUser(it, notificationMessage, "/tasks/${savedTask.id}")
        }

        return savedTask
    }

    fun findTaskById(id: UUID): Task {
        return taskRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Task", "id", id) }
    }
}
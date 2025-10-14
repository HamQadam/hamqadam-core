package ir.hamqadam.core.service.workflow

import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.workflow.dto.TaskCreationRequest
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.model.Task
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import ir.hamqadam.core.features.workflow.service.TaskService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockitoExtension::class)
class TaskServiceTest {

    @Mock private lateinit var taskRepository: TaskRepository
    @Mock private lateinit var projectRepository: ProjectRepository
    @Mock private lateinit var userRepository: UserRepository
    @Mock private lateinit var notificationManager: NotificationManager
    @Mock private lateinit var localeService: LocaleService

    @InjectMocks
    private lateinit var taskService: TaskService

    @Test
    fun `createTask should create task and notify assignee`() {
        // ARRANGE
        val creator = User(id = UUID.randomUUID(), email = "creator@example.com", fullName = mock())
        val assignee = User(id = UUID.randomUUID(), email = "assignee@example.com", fullName = mock())
        val project = Project(id = UUID.randomUUID(), name = mock(), descriptivePost = mock(), owner = creator)
        val request = TaskCreationRequest(
            title = mock(),
            projectId = project.id,
            assigneeId = assignee.id
        )

        whenever(projectRepository.findById(project.id)).thenReturn(Optional.of(project))
        whenever(userRepository.findById(assignee.id)).thenReturn(Optional.of(assignee))
        whenever(taskRepository.save(any<Task>())).thenAnswer { it.arguments[0] }
        whenever(localeService.getI18nMessage(any(), any(), any())).thenReturn(mock())

        // ACT
        val createdTask = taskService.createTask(request, creator)

        // ASSERT
        assertNotNull(createdTask)
        assertEquals(project.id, createdTask.project.id)
        assertEquals(assignee.id, createdTask.assignee?.id)

        // Verify notification was sent
        verify(notificationManager, times(1)).notifyUser(eq(assignee), any(), any())
    }

    @Test
    fun `createTask should create task without notifying if assignee is null`() {
        // ARRANGE
        val creator = User(id = UUID.randomUUID(), email = "creator@example.com", fullName = mock())
        val project = Project(id = UUID.randomUUID(), name = mock(), descriptivePost = mock(), owner = creator)
        val request = TaskCreationRequest(
            title = mock(),
            projectId = project.id,
            assigneeId = null // No assignee
        )

        whenever(projectRepository.findById(project.id)).thenReturn(Optional.of(project))
        whenever(taskRepository.save(any<Task>())).thenAnswer { it.arguments[0] }

        // ACT
        taskService.createTask(request, creator)

        // ASSERT
        // Verify notification was NOT sent
        verify(notificationManager, never()).notifyUser(any(), any(), any())
    }
}
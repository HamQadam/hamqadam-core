package ir.hamqadam.core.service.reporting

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.reporting.dto.WorklogSubmissionRequest
import ir.hamqadam.core.features.reporting.model.WorkLog
import ir.hamqadam.core.features.reporting.repository.TeamPulseRepository
import ir.hamqadam.core.features.reporting.repository.WorklogRepository
import ir.hamqadam.core.features.reporting.service.ReportingService
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.SprintRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.util.*

@ExtendWith(MockitoExtension::class)
class ReportingServiceTest {

    @Mock private lateinit var worklogRepository: WorklogRepository
    @Mock private lateinit var teamPulseRepository: TeamPulseRepository
    @Mock private lateinit var projectRepository: ProjectRepository
    @Mock private lateinit var sprintRepository: SprintRepository

    @InjectMocks
    private lateinit var reportingService: ReportingService

    @Test
    fun `submitWorklog should create a worklog linked to a project`() {
        // ARRANGE
        val user = User(id = UUID.randomUUID(), email = "test@example.com", fullName = mock())
        val project = Project(id = UUID.randomUUID(), name = mock(), descriptivePost = mock(), owner = user)
        val request = WorklogSubmissionRequest(
            projectId = project.id,
            content = "Worked on feature X.",
            logDate = LocalDate.now()
        )

        whenever(projectRepository.findById(project.id)).thenReturn(Optional.of(project))
        whenever(worklogRepository.save(any<WorkLog>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = reportingService.submitWorklog(request, user)

        // ASSERT
        assertNotNull(result)
        assertEquals(project.id, result.project?.id)
        assertEquals("Worked on feature X.", result.content)
        assertEquals(user.id, result.user.id)
    }
}
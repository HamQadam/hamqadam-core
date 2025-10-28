package ir.hamqadam.core.controller.reporting

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.reporting.dto.WorklogSubmissionRequest
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportingControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository,
    private val projectRepository: ProjectRepository
) {
    private lateinit var testUser: User
    private lateinit var testProject: Project

    @BeforeEach
    fun setup() {
        userRepository.deleteAll()
        projectRepository.deleteAll()
        testUser = userRepository.save(User(email = "reporting.user@example.com", fullName = I18nString("Reporting User", "", "")))
        testProject = projectRepository.save(Project(name = I18nString("Reporting Project", "", ""), descriptivePost = mock(), owner = testUser))
    }

    @Test
    @WithMockUser("reporting.user@example.com")
    fun `submitWorklog should return 201 Created for a valid request`() {
        val request = WorklogSubmissionRequest(
            projectId = testProject.id,
            content = "Completed the integration tests for the reporting module.",
            logDate = LocalDate.now()
        )

        mockMvc.post("/api/v1/reporting/worklogs") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.content") { value("Completed the integration tests for the reporting module.") }
            jsonPath("$.data.user.id") { value(testUser.id.toString()) }
            jsonPath("$.data.projectId") { value(testProject.id.toString()) }
        }
    }

    @Test
    @WithMockUser("reporting.user@example.com")
    fun `submitTeamPulse should return 201 Created`() {
        // For simplicity, we are not creating a real Sprint entity, so sprintId is null.
        val requestJson = """
        {
            "sprintId": null,
            "satisfactionRating": 5,
            "workloadRating": 3,
            "comment": "This week was productive."
        }
        """.trimIndent()

        mockMvc.post("/api/v1/reporting/team-pulses") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.satisfactionRating") { value(5) }
            jsonPath("$.data.user.id") { value(testUser.id.toString()) }
        }
    }
}
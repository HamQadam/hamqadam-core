package ir.hamqadam.core.controller.workflow

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.workflow.dto.ProjectCreationRequest
import ir.hamqadam.core.features.workflow.dto.TaskCreationRequest
import ir.hamqadam.core.features.workflow.service.ProjectService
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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WorkflowControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository,
    private val projectService: ProjectService // Inject real service to create a project for task tests
) {

    private lateinit var testUser: User

    @BeforeEach
    fun setup() {
        userRepository.deleteAll()
        testUser = userRepository.save(User(email = "test.user@example.com", fullName = I18nString("Test", "تست", "")))
    }

    @Test
    @WithMockUser(username = "test.user@example.com", authorities = ["project:create"])
    fun `createProject should return 201 Created for authorized user`() {
        val request = ProjectCreationRequest(
            name = I18nString("API Project", "پروژه API", null),
            description = I18nString("Desc", "توضیحات", null)
        )

        mockMvc.post("/api/v1/workflow/projects") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.name.en") { value("API Project") }
            jsonPath("$.data.creator.id") { value(testUser.id.toString()) }
        }
    }

    @Test
    @WithMockUser(username = "test.user@example.com", authorities = ["task:create"]) // Missing project:create
    fun `createProject should return 403 Forbidden for user without permission`() {
        val request = ProjectCreationRequest(name = mock(), description = mock())

        mockMvc.post("/api/v1/workflow/projects") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isForbidden() }
        }
    }

    @Test
    // This user is the creator, so they will automatically get PROJECT_ADMIN role
    @WithMockUser(username = "test.user@example.com")
    fun `createTask should return 201 Created for project admin`() {
        // ARRANGE: First, create a project as this user
        val projectRequest = ProjectCreationRequest(I18nString("My Project", "", null), I18nString("", "", null))
        val project = projectService.createProject(projectRequest, testUser)

        val taskRequest = TaskCreationRequest(
            title = I18nString("My Task", "", null),
            projectId = project.id,
            assigneeId = null
        )

        // ACT & ASSERT
        mockMvc.post("/api/v1/workflow/tasks") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(taskRequest)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.title.en") { value("My Task") }
            jsonPath("$.data.project.id") { value(project.id.toString()) }
        }
    }
}
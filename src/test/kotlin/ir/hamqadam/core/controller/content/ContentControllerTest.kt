package ir.hamqadam.core.controller.content

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.content.dto.CommentCreationRequest
import ir.hamqadam.core.features.content.dto.PostCreationRequest
import ir.hamqadam.core.features.content.dto.ReactionRequest
import ir.hamqadam.core.features.content.model.PostStatus
import ir.hamqadam.core.features.content.model.PostType
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.share.model.AuthorType
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.multipart
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import java.util.*

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ContentControllerTest @Autowired constructor(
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

        testUser = userRepository.save(User(email = "content.user@example.com", fullName = I18nString("Content User", "کاربر محتوا", "")))
        testProject = projectRepository.save(Project(name = I18nString("Test Project", "پروژه تست", ""), descriptivePost = mock(), owner = testUser))
    }

    @Test
    @WithMockUser("content.user@example.com")
    fun `addComment should return 201 Created for a valid request`() {
        val request = CommentCreationRequest(
            content = "My first comment on the project",
            parentEntityId = testProject.id,
            parentEntityType = "PROJECT",
            parentCommentId = null
        )

        mockMvc.post("/api/v1/content/comments") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.content") { value("My first comment on the project") }
            jsonPath("$.data.author.id") { value(testUser.id.toString()) }
            jsonPath("$.data.parentEntityType") { value("PROJECT") }
        }
    }

    @Test
    @WithMockUser("content.user@example.com")
    fun `uploadFile should return 201 Created and attach file to project`() {
        val file = MockMultipartFile(
            "file", // This name must match the @RequestParam name in the controller
            "test-document.txt",
            MediaType.TEXT_PLAIN_VALUE,
            "This is the file content.".toByteArray()
        )

        mockMvc.multipart("/api/v1/files/upload") {
            file(file)
            param("parentEntityType", "PROJECT")
            param("parentEntityId", testProject.id.toString())
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.fileName") { value("test-document.txt") }
            jsonPath("$.data.uploader.id") { value(testUser.id.toString()) }
            jsonPath("$.data.fileUrl") { exists() }
        }
    }


    @Test
    @WithMockUser("content.user@example.com")
    fun `createPost should return 201 Created for a valid standalone post`() {
        val request = PostCreationRequest(
            title = I18nString("My First Post", "اولین پست من", null),
            contentBody = "This is the body of the post.",
            status = PostStatus.PUBLISHED,
            parentEntityId = null,
            parentEntityType = null,
            postType = PostType.ARTICLE,
            authorType = AuthorType.USER
        )

        mockMvc.post("/api/v1/content/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.title.en") { value("My First Post") }
            jsonPath("$.data.author.id") { value(testUser.id.toString()) }
        }
    }

    @Test
    @WithMockUser("content.user@example.com")
    fun `addReaction should return 200 OK and create a reaction`() {
        // We'll react to the testProject created in the setup
        val request = ReactionRequest(
            reactionType = "LIKE",
            parentEntityId = testProject.id,
            parentEntityType = "PROJECT"
        )

        mockMvc.post("/api/v1/content/reactions") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.reactionType") { value("LIKE") }
            jsonPath("$.data.reacter.id") { value(testUser.id.toString()) }
        }
    }
}
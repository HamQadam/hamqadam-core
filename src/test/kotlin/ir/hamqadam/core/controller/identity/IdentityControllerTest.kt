package ir.hamqadam.core.controller.identity

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.identity.dto.TeamCreationRequestDTO
import ir.hamqadam.core.features.identity.dto.TeamInviteRequestDTO
import ir.hamqadam.core.features.identity.model.Team
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.TeamRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.security.permissions.TeamSecurityService
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

import org.mockito.ArgumentMatchers.* // [FIX] Import all argument matchers
import org.mockito.Mockito.`when` // [FIX] Explicit import for `when`

/**
 * Integration tests for the IdentityController.
 * This test loads the full Spring application context and uses MockMvc to send real HTTP requests to the endpoints.
 */
@SpringBootTest // Loads the entire application context for the test.
@AutoConfigureMockMvc // Configures MockMvc to be used for sending requests.
@Transactional // Ensures each test runs in a transaction that is rolled back at the end.
class IdentityControllerTest @Autowired constructor(
    private val mockMvc: MockMvc, // The main tool for performing HTTP requests.
    private val objectMapper: ObjectMapper, // Helper to convert objects to JSON strings.
    private val userRepository: UserRepository, // Injecting real repositories to set up data.
    private val teamRepository: TeamRepository
) {

    // We can mock specific beans in the context if needed.
    // Here, we mock the security service to easily control access for our tests.
    @MockBean
    private lateinit var teamSecurityService: TeamSecurityService

    private lateinit var testUser: User

    @BeforeEach
    fun setUp() {
        // Clear previous data and create a fresh user for each test.
        userRepository.deleteAll()
        testUser = userRepository.save(User(
            email = "testuser@example.com",
            fullName = I18nString("Test User", "کاربر تستی", null)
        ))
    }

    @Test
    // Simulates a request from a user who is authenticated with the username "testuser@example.com"
    @WithMockUser("testuser@example.com")
    fun `createTeam should return 201 Created for a valid request`() {
        // ARRANGE
        val request = TeamCreationRequestDTO(
            handle = "my-awesome-team",
            name = I18nString("Awesome Team", "تیم فوق‌العاده", null)
        )

        // ACT & ASSERT
        mockMvc.post("/api/v1/identity/teams") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() } // Expect HTTP 201 Created
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.handle") { value("my-awesome-team") }
            jsonPath("$.data.members[0].user.fullName.en") { value("Test User") }
        }
    }

    @Test
    @WithMockUser("testuser@example.com")
    fun `createTeam should return 400 Bad Request if handle already exists`() {
        // ARRANGE
        // First, create a team with the handle we are going to reuse.
        teamRepository.save(Team(handle = "duplicate-handle", name = I18nString("First Team", "تیم اول", null)))

        val request = TeamCreationRequestDTO(
            handle = "duplicate-handle",
            name = I18nString("Second Team", "تیم دوم", null)
        )

        // ACT & ASSERT
        mockMvc.post("/api/v1/identity/teams") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() } // Expect HTTP 400 Bad Request
            jsonPath("$.isSuccess") { value(false) }
            jsonPath("$.error.message") { value("team.handle.alreadyExists") }
        }
    }

    @Test
    @WithMockUser("testuser@example.com")
    fun `inviteUser should return 200 OK when user is a team admin`() {
        // ARRANGE
        // Simulate that the security check passes: our test user IS a team admin.
        `when`(teamSecurityService.isTeamAdmin(any(UUID::class.java), eq("testuser@example.com"))).thenReturn(true)

        val team = teamRepository.save(Team(handle = "admin-team", name = I18nString("Admin Team", "تیم ادمین", null)))
        val userToInvite = userRepository.save(User(
            email = "invitee@example.com",
            fullName = I18nString("Invited User", "کاربر دعوت شده", null)
        ))

        val request = TeamInviteRequestDTO(userIdToInvite = userToInvite.id)

        // ACT & ASSERT
        mockMvc.post("/api/v1/identity/teams/${team.id}/invitations") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            jsonPath("$.isSuccess") { value(true) }
            // Check that the response now contains two members (the admin and the invited user).
            jsonPath("$.data.members.length()") { value(2) }
        }
    }

    @Test
    @WithMockUser("testuser@example.com")
    fun `inviteUser should return 403 Forbidden when user is NOT a team admin`() {
        // ARRANGE
        // Simulate that the security check fails: our test user is NOT a team admin.
        `when`(teamSecurityService.isTeamAdmin(any(UUID::class.java), eq("testuser@example.com"))).thenReturn(false)

        val teamId = UUID.randomUUID()
        val request = TeamInviteRequestDTO(userIdToInvite = UUID.randomUUID())

        // ACT & ASSERT
        mockMvc.post("/api/v1/identity/teams/${teamId}/invitations") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isForbidden() } // Expect HTTP 403 Forbidden because of @PreAuthorize
        }
    }
}
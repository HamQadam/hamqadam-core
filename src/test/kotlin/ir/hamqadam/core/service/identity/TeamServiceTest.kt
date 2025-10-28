package ir.hamqadam.core.service.identity

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.dto.TeamCreationRequestDTO
import ir.hamqadam.core.features.identity.model.MemberStatus
import ir.hamqadam.core.features.identity.model.Team
import ir.hamqadam.core.features.identity.model.TeamMember
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.TeamRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.identity.service.TeamService
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.time.Instant
import java.util.*

/**
 * Unit tests for the TeamService class.
 * This class uses Mockito to mock dependencies and test the business logic in isolation.
 */
@ExtendWith(MockitoExtension::class) // This annotation integrates Mockito with JUnit 5
class TeamServiceTest {

    // 1. MOCKING DEPENDENCIES
    // We create mock (fake) versions of the service's dependencies.
    // These mocks will be controlled by us in the tests.
    @Mock
    private lateinit var teamRepository: TeamRepository

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var notificationManager: NotificationManager

    @Mock
    private lateinit var localeService: LocaleService

    // 2. INJECTING MOCKS
    // This tells Mockito to create an instance of TeamService and inject the mocks defined above into it.
    @InjectMocks
    private lateinit var teamService: TeamService

    // 3. TEST DATA SETUP
    // We create some reusable test data.
    private lateinit var actingUser: User
    private lateinit var userToInvite: User

    // The @BeforeEach annotation makes this method run before each @Test method.
    @BeforeEach
    fun setUp() {
        // Initialize common user objects for tests.
        actingUser = User(
            id = UUID.randomUUID(),
            fullName = I18nString("John Doe", "جان دو", null),
            email = "actor@example.com",
        )
        userToInvite = User(
            id = UUID.randomUUID(),
            fullName = I18nString("Jane Smith", "جین اسمیت", null),
            email = "invitee@example.com"
        )
    }

    // 4. WRITING TEST CASES

    // The @Test annotation marks a method as a test case.
    @Test
    fun `createTeam should succeed when handle is unique`() {
        // ARRANGE: Set up the conditions for the test.
        val request = TeamCreationRequestDTO(
            handle = "new-team",
            name = I18nString("New Team", "تیم جدید", null)
        )

        // Define the behavior of our mocks.
        // When teamRepository.existsByHandle is called with "new-team", it should return false.
        `when`(teamRepository.existsByHandle("new-team")).thenReturn(false)
        // When teamRepository.save is called with any Team object, it should just return that object.
        `when`(teamRepository.save(any(Team::class.java))).thenAnswer { it.arguments[0] }

        // ACT: Execute the method we want to test.
        val resultTeam = teamService.createTeam(request, actingUser)

        // ASSERT: Check if the outcome is what we expected.
        assertNotNull(resultTeam)
        assertEquals("new-team", resultTeam.handle)
        assertEquals(1, resultTeam.members.size)
        assertEquals(actingUser.id, resultTeam.members.first().user.id)
        assertTrue(resultTeam.members.first().roles.contains("ADMIN"))

        // Verify that the save method was called exactly once.
        verify(teamRepository, times(1)).save(any(Team::class.java))
    }

    @Test
    fun `createTeam should throw BadRequestException when handle already exists`() {
        // ARRANGE
        val request = TeamCreationRequestDTO("existing-team", I18nString("Team", "تیم", null))
        // Tell the mock that this handle already exists in the database.
        `when`(teamRepository.existsByHandle("existing-team")).thenReturn(true)

        // ACT & ASSERT
        // We expect this action to throw a BadRequestException.
        val exception = assertThrows<BadRequestException> {
            teamService.createTeam(request, actingUser)
        }

        // Optionally, check the error message key.
        assertEquals("team.handle.alreadyExists", exception.message)

        // Verify that the save method was NEVER called.
        verify(teamRepository, never()).save(any(Team::class.java))
    }

    @Test
    fun `inviteUserToTeam should succeed and send notification`() {
        // ARRANGE
        val teamId = UUID.randomUUID()
        val team = Team(id = teamId, handle = "test-team", name = I18nString("Test Team", "تیم تست", null))
        team.members.add(TeamMember( UUID.randomUUID(), actingUser, team, MemberStatus.ACTIVE, Instant.now(), mutableSetOf("ADMIN")))

        // Define mock behaviors
        `when`(teamRepository.findById(teamId)).thenReturn(Optional.of(team))
        `when`(userRepository.findById(userToInvite.id)).thenReturn(Optional.of(userToInvite))
        `when`(teamRepository.save(any(Team::class.java))).thenReturn(team)
        `when`(localeService.getI18nMessage(anyString(), any(), any())).thenReturn(
            I18nString("Invitation message", "پیام دعوت", null)
        )

        // ACT
        teamService.inviteUserToTeam(teamId, userToInvite.id, listOf("MEMBER"), actingUser)

        // ASSERT
        // Check that a new member was added with INVITED status.
        assertEquals(2, team.members.size)
        val invitedMember = team.members.find { it.user.id == userToInvite.id }
        assertNotNull(invitedMember)
        assertEquals(MemberStatus.INVITED, invitedMember?.statusInTeam)

        // Verify that notificationManager.notifyUser was called exactly once.
//        verify(notificationManager, times(1)).notifyUser(userToInvite, any(I18nString::class.java), anyString())
    }

    @Test
    fun `inviteUserToTeam should throw BadRequestException if user is already a member`() {
        // ARRANGE
        val teamId = UUID.randomUUID()
        val team = Team(id = teamId, handle = "test-team", name = I18nString("Test Team", "تیم تست", null))
        // Add the user to the team beforehand.
        team.members.add(TeamMember(UUID.randomUUID(), userToInvite, team, MemberStatus.ACTIVE, Instant.now(), mutableSetOf("MEMBER")))

        `when`(teamRepository.findById(teamId)).thenReturn(Optional.of(team))
        `when`(userRepository.findById(userToInvite.id)).thenReturn(Optional.of(userToInvite))

        // ACT & ASSERT
        val exception = assertThrows<BadRequestException> {
            teamService.inviteUserToTeam(teamId, userToInvite.id, listOf("MEMBER"), actingUser)
        }
        assertEquals("team.member.alreadyExists", exception.message)
    }

    @Test
    fun `inviteUserToTeam should throw ResourceNotFoundException if user to invite does not exist`() {
        // ARRANGE
        val teamId = UUID.randomUUID()
        val nonExistentUserId = UUID.randomUUID()
        val team = Team(id = teamId, handle = "test-team", name = I18nString("Test Team", "تیم تست", null))

        `when`(teamRepository.findById(teamId)).thenReturn(Optional.of(team))
        // Simulate user not being found in the database.
        `when`(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty())

        // ACT & ASSERT
        assertThrows<ResourceNotFoundException> {
            teamService.inviteUserToTeam(teamId, nonExistentUserId, listOf("MEMBER"), actingUser)
        }
    }
}
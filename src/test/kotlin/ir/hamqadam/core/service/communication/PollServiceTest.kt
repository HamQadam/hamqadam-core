package ir.hamqadam.core.service.communication

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.communication.dto.PollCreationRequest
import ir.hamqadam.core.features.communication.model.Poll
import ir.hamqadam.core.features.communication.model.PollOption
import ir.hamqadam.core.features.communication.repository.PollOptionRepository
import ir.hamqadam.core.features.communication.repository.PollRepository
import ir.hamqadam.core.features.communication.repository.PollVoteRepository
import ir.hamqadam.core.features.communication.service.PollService
import ir.hamqadam.core.features.identity.model.User
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class PollServiceTest {

    @Mock private lateinit var repository: PollRepository
    @Mock private lateinit var voteRepository: PollVoteRepository
    @Mock private lateinit var pollOptionRepository: PollOptionRepository

    @InjectMocks
    private lateinit var pollService: PollService

    @Test
    fun `createPoll should succeed with valid data`() {
        // ARRANGE
        val creator = User(id = UUID.randomUUID(), email = "creator@example.com", fullName = mock())
        val request = PollCreationRequest(
            question = "What is your favorite color?",
            options = listOf("Blue", "Green")
        )
        whenever(repository.save(any<Poll>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = pollService.createPoll(request, creator)

        // ASSERT
        assertEquals("What is your favorite color?", result.question)
        assertEquals(2, result.options.size)
        assertEquals("Blue", result.options[0].text)
    }

    @Test
    fun `vote should throw BadRequestException if user has already voted`() {
        // ARRANGE
        val voter = User(id = UUID.randomUUID(), email = "voter@example.com", fullName = mock())
        val pollId = UUID.randomUUID()
        val pollOptionId = UUID.randomUUID()
        val mockPoll = Poll(id = pollId, question = "Test", creator = mock())
        val mockOption = PollOption(id = pollOptionId, text = "Option 1", poll = mockPoll)

        whenever(pollOptionRepository.findById(pollOptionId)).thenReturn(Optional.of(mockOption))
        // Simulate that a vote from this user for this poll already exists
        whenever(voteRepository.existsByIdAndUserId(pollId, voter.id)).thenReturn(true)

        // ACT & ASSERT
        val exception = assertThrows<BadRequestException> {
            pollService.vote(pollOptionId, voter)
        }
        assertEquals("poll.vote.alreadyVoted", exception.message)
    }
}
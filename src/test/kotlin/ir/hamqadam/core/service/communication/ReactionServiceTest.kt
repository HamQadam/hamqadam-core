package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.content.ReactionRequest
import ir.hamqadam.core.model.communication.Reaction
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.ReactionRepository
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class ReactionServiceTest {

    @Mock
    private lateinit var repository: ReactionRepository
    @Mock
    private lateinit var validator: PolymorphicTargetValidator

    @InjectMocks
    private lateinit var reactionService: ReactionService

    @Test
    fun `addOrUpdateReaction should create a new reaction if none exists`() {
        // ARRANGE
        val reacter = User(id = UUID.randomUUID(), email = "user@example.com", fullName = mock())
        val postId = UUID.randomUUID()
        val request = ReactionRequest(
            reactionType = "LIKE",
            parentEntityId = postId,
            parentEntityType = "POST"
        )

        whenever(repository.findByReacterAndParentEntityIdAndParentEntityType(reacter, postId, "POST"))
            .thenReturn(Optional.empty()) // Simulate no existing reaction
        whenever(repository.save(any<Reaction>())).thenAnswer { it.arguments[0] }
        doNothing().whenever(validator).validate("POST", postId)

        // ACT
        val result = reactionService.addOrUpdateReaction(request, reacter)

        // ASSERT
        assertEquals("LIKE", result.reactionType)
        verify(repository, times(1)).save(any())
    }

    @Test
    fun `addOrUpdateReaction should update an existing reaction`() {
        // ARRANGE
        val reacter = User(id = UUID.randomUUID(), email = "user@example.com", fullName = mock())
        val postId = UUID.randomUUID()
        val existingReaction = Reaction(
            id = UUID.randomUUID(),
            reactionType = "LIKE",
            reacter = reacter,
            parentEntityId = postId,
            parentEntityType = "POST"
        )
        val request = ReactionRequest(
            reactionType = "HEART", // User changes their reaction from LIKE to HEART
            parentEntityId = postId,
            parentEntityType = "POST"
        )

        whenever(repository.findByReacterAndParentEntityIdAndParentEntityType(reacter, postId, "POST"))
            .thenReturn(Optional.of(existingReaction)) // Simulate an existing reaction
        whenever(repository.save(any<Reaction>())).thenAnswer { it.arguments[0] }
        doNothing().whenever(validator).validate("POST", postId)

        // ACT
        val result = reactionService.addOrUpdateReaction(request, reacter)

        // ASSERT
        assertEquals("HEART", result.reactionType) // The type should be updated
        assertEquals(existingReaction.id, result.id) // It should be the same entity, not a new one
        verify(repository, times(1)).save(any())
    }
}
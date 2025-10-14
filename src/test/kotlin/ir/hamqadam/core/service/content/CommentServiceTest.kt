package ir.hamqadam.core.service.content

import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.content.dto.CommentCreationRequest
import ir.hamqadam.core.features.content.model.Comment
import ir.hamqadam.core.features.content.repository.CommentRepository
import ir.hamqadam.core.features.content.service.CommentService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class CommentServiceTest {

    @Mock
    private lateinit var commentRepository: CommentRepository
    @Mock
    private lateinit var validator: PolymorphicTargetValidator
    @Mock
    private lateinit var notificationManager: NotificationManager // Mocked even if not used yet
    @Mock
    private lateinit var localeService: LocaleService


    @InjectMocks
    private lateinit var commentService: CommentService

    @Test
    fun `addComment should succeed for a valid parent entity`() {
        // ARRANGE
        val author = User(id = UUID.randomUUID(), email = "test@test.com", fullName = mock())
        val projectId = UUID.randomUUID()
        val request = CommentCreationRequest(
            content = "This is a test comment",
            parentEntityId = projectId,
            parentEntityType = "PROJECT",
            parentCommentId = null
        )

        // Assume the validator confirms the parent entity exists
        doNothing().whenever(validator).validate("PROJECT", projectId)
        whenever(commentRepository.save(any<Comment>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = commentService.addComment(request, author)

        // ASSERT
        assertNotNull(result)
        assertEquals("This is a test comment", result.content)
        assertEquals(author.id, result.author.id)
        assertEquals(projectId, result.parentEntityId)

        // Verify that the validator was called
        verify(validator, times(1)).validate("PROJECT", projectId)
        // Verify that the comment was saved
        verify(commentRepository, times(1)).save(any<Comment>())
    }

    @Test
    fun `addComment should handle threaded comments correctly`() {
        // ARRANGE
        val author = User(id = UUID.randomUUID(), email = "test@test.com", fullName = mock())
        val postId = UUID.randomUUID()
        val parentCommentId = UUID.randomUUID()
        val parentComment = Comment(id = parentCommentId, content = "Parent", author = mock(), parentEntityId = postId, parentEntityType = "POST", parentComment = null)

        val request = CommentCreationRequest(
            content = "This is a reply",
            parentEntityId = postId,
            parentEntityType = "POST",
            parentCommentId = parentCommentId
        )

        doNothing().whenever(validator).validate("POST", postId)
        whenever(commentRepository.findById(parentCommentId)).thenReturn(Optional.of(parentComment))
        whenever(commentRepository.save(any<Comment>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = commentService.addComment(request, author)

        // ASSERT
        assertNotNull(result.parentComment)
        assertEquals(parentCommentId, result.parentComment?.id)
    }
}
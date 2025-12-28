package ir.hamqadam.core.service.content

import ir.hamqadam.core.features.content.dto.PostCreationRequest
import ir.hamqadam.core.features.content.dto.PostUpdateRequest
import ir.hamqadam.core.features.content.model.Post
import ir.hamqadam.core.features.content.model.PostStatus
import ir.hamqadam.core.features.content.repository.PostRepository
import ir.hamqadam.core.features.content.service.PostService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.model.I18nString
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.time.Instant
import java.util.*

@ExtendWith(MockitoExtension::class)
class PostServiceTest {

    @Mock
    private lateinit var repository: PostRepository
    @Mock
    private lateinit var validator: PolymorphicTargetValidator

    @InjectMocks
    private lateinit var postService: PostService

    @Test
    fun `createPost should validate parent if provided`() {
        // ARRANGE
        val author = User(id = UUID.randomUUID(), email = "author@example.com", fullName = mock())
        val projectId = UUID.randomUUID()
        val request = PostCreationRequest(
            title = I18nString("Title", "عنوان", null),
            contentBody = "Body",
            parentEntityType = "PROJECT",
            parentEntityId = projectId
        )

        whenever(repository.save(any<Post>())).thenAnswer { it.arguments[0] }
        doNothing().whenever(validator).validate("PROJECT", projectId)

        // ACT
        postService.createPost(request, author)

        // ASSERT
        verify(validator, times(1)).validate("PROJECT", projectId)
        verify(repository, times(1)).save(any<Post>())
    }

    @Test
    fun `updatePost should modify existing post fields`() {
        // ARRANGE
        val postId = UUID.randomUUID()
        val originalPost = Post(
            id = postId,
            title = I18nString("Old Title", "", null),
            contentBody = "Old Content",
            status = PostStatus.DRAFT,
            author = mock(),
            postType = mock(),
            authorType = mock()
        )
        val updateRequest = PostUpdateRequest(
            title = I18nString("New Title", "", null),
            status = PostStatus.PUBLISHED,
            contentBody = null,
            slug = TODO(),
            coverImageUrl = TODO(),
            tags = TODO() // contentBody is not updated in this request
        )

        whenever(repository.findById(postId)).thenReturn(Optional.of(originalPost))
        whenever(repository.existsById(postId)).thenReturn(true)
        whenever(repository.save(any<Post>())).thenAnswer { it.arguments[0] }

        // ACT
        val updatedPost = postService.updatePost(postId, updateRequest)

        // ASSERT
        assertEquals("New Title", updatedPost.title.en)
        assertEquals("Old Content", updatedPost.contentBody) // Should remain unchanged
        assertEquals(PostStatus.PUBLISHED, updatedPost.status)
    }
}
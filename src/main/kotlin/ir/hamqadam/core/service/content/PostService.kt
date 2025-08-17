package ir.hamqadam.core.service.content

import ir.hamqadam.core.dto.content.PostCreationRequest
import ir.hamqadam.core.dto.content.PostUpdateRequest
import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.content.PostRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class PostService(
    private val repository: PostRepository,
    private val validator: PolymorphicTargetValidator
) : BaseService<Post, UUID>(repository, "Post") {

    /**
     * Creates a new post, optionally linking it to a parent entity.
     */
    fun createPost(request: PostCreationRequest, author: User): Post {
        // If a parent is specified, validate its existence
        if (request.parentEntityType != null && request.parentEntityId != null) {
            validator.validate(request.parentEntityType, request.parentEntityId)
        }

        val post = Post(
            title = request.title,
            contentBody = request.contentBody,
            author = author,
            postType = request.postType,
            authorType = request.authorType,
            status = request.status,
            parentEntityType = request.parentEntityType?.uppercase(),
            parentEntityId = request.parentEntityId
        )
        return super.create(post)
    }

    /**
     * Updates an existing post.
     */
    fun updatePost(postId: UUID, request: PostUpdateRequest): Post {
        val post = findById(postId)
        request.title?.let { post.title = it }
        request.contentBody?.let { post.contentBody = it }
        request.status?.let { post.status = it }
        post.updatedAt = Instant.now()
        return super.update(postId, post)
    }
}
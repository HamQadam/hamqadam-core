package ir.hamqadam.core.features.content.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.content.dto.PostCreationRequest
import ir.hamqadam.core.features.content.dto.PostUpdateRequest
import ir.hamqadam.core.features.content.model.Post
import ir.hamqadam.core.features.content.repository.PostRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.service.BaseService
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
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

    fun createPost(request: PostCreationRequest, author: User): Post {
        if (request.parentEntityType != null && request.parentEntityId != null) {
            validator.validate(request.parentEntityType, request.parentEntityId)
        }

        // Simple Slug generation logic if not provided
        val finalSlug = request.slug ?: generateSlug(request.title.en ?: "post")

        // Ensure slug uniqueness (Simple check)
        // if (repository.existsBySlug(finalSlug)) throw BadRequestException("Slug already exists")

        val post = Post(
            title = request.title,
            slug = finalSlug, // [NEW]
            contentBody = request.contentBody,
            coverImageUrl = request.coverImageUrl, // [NEW]
            tags = request.tags.toMutableList(), // [NEW]
            author = author,
            postType = request.postType,
            authorType = request.authorType,
            status = request.status,
            parentEntityType = request.parentEntityType?.uppercase(),
            parentEntityId = request.parentEntityId
        )
        return super.create(post)
    }

    fun updatePost(postId: UUID, request: PostUpdateRequest): Post {
        val post = findById(postId)
        request.title?.let { post.title = it }
        request.contentBody?.let { post.contentBody = it }
        request.status?.let { post.status = it }

        // [NEW Fields]
        request.slug?.let { post.slug = it }
        request.coverImageUrl?.let { post.coverImageUrl = it }
        request.tags?.let {
            post.tags.clear()
            post.tags.addAll(it)
        }

        post.updatedAt = Instant.now()
        return super.update(postId, post)
    }

    private fun generateSlug(title: String): String {
        return title.lowercase().replace(" ", "-").replace(Regex("[^a-z0-9-]"), "") + "-" + UUID.randomUUID().toString().substring(0, 4)
    }
}
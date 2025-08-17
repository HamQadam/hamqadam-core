package ir.hamqadam.core.service.content

import ir.hamqadam.core.dto.content.PostCreationRequest
import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.content.PostRepository
import ir.hamqadam.core.service.BaseService
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PostService(
    repository: PostRepository
) : BaseService<Post, UUID>(repository, "Post") {

    fun createPost(request: PostCreationRequest, author: User): Post {
        val post = Post(
            title = request.title,
            contentBody = request.contentBody,
            author = author,
            postType = request.postType,
            authorType = request.authorType,
            status = request.status,
            parentEntityType = request.parentEntityType,
            parentEntityId = request.parentEntityId
        )
        return super.create(post)
    }
}
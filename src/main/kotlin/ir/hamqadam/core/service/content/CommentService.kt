package ir.hamqadam.core.service.content

import ir.hamqadam.core.dto.content.CommentCreationRequest
import ir.hamqadam.core.model.content.Comment
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.content.CommentRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.notification.NotificationManager
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class CommentService(
    private val repository: CommentRepository,
    private val validator: PolymorphicTargetValidator,
    private val notificationManager: NotificationManager
) : BaseService<Comment, UUID>(repository, "Comment") {

    fun addComment(request: CommentCreationRequest, author: User): Comment {
        // Ensure the parent entity (e.g., Post) exists
        validator.validate(request.parentEntityType, request.parentEntityId)

        val parentComment = request.parentCommentId?.let { findById(it) }

        val comment = Comment(
            content = request.content,
            author = author,
            parentEntityType = request.parentEntityType.uppercase(),
            parentEntityId = request.parentEntityId,
            parentComment = parentComment
        )
        val savedComment = super.create(comment)

        // TODO: Notify the author of the parent entity about the new comment
        // notificationManager.notifyUser(...)

        return savedComment
    }
}
package ir.hamqadam.core.features.content.service

import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.content.dto.CommentCreationRequest
import ir.hamqadam.core.features.content.model.Comment
import ir.hamqadam.core.features.content.repository.CommentRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.share.service.BaseService
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class CommentService(
    repository: CommentRepository,
    private val validator: PolymorphicTargetValidator,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService
) : BaseService<Comment, UUID>(repository, "Comment") {

    /**
     * Adds a new comment to a parent entity (like a Project or Task).
     *
     * @param request The DTO containing the comment details.
     * @param author The user who is creating the comment.
     * @return The newly created Comment entity.
     */
    fun addComment(request: CommentCreationRequest, author: User): Comment {
        // 1. Validate that the parent entity (e.g., Post, Project, Task) actually exists.
        validator.validate(request.parentEntityType, request.parentEntityId)

        // 2. If it's a reply, find the parent comment.
        val parentComment = request.parentCommentId?.let {
            findById(it)
        }

        val comment = Comment(
            content = request.content,
            author = author,
            parentEntityType = request.parentEntityType.uppercase(),
            parentEntityId = request.parentEntityId,
            parentComment = parentComment
        )

        val savedComment = super.create(comment)

        // 3. TODO: Notify the author of the parent entity (e.g., project owner) about the new comment.
        // This requires fetching the parent entity and its author, which can be implemented later.
        // For example:
        // val notificationMessage = localeService.getI18nMessage("notification.comment.new", author.fullName)
        // notificationManager.notifyUser(parentEntityOwner, notificationMessage, "/path/to/entity/${request.parentEntityId}")

        return savedComment
    }
}
package ir.hamqadam.core.service.impl

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.exception.ValidationException
import ir.hamqadam.core.model.Comment
import ir.hamqadam.core.model.User
import ir.hamqadam.core.repository.CommentRepository
import ir.hamqadam.core.repository.PostRepository
import org.slf4j.LoggerFactory
import org.springframework.data.annotation.Id
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

sealed class Commentable {
    abstract val id: String
    val type: String get() = this::class.simpleName!!
}

@Document(collection = "posts")
data class Post(
    @Id
    override val id: String,
    val title: String,
) : Commentable()

@Service
@Transactional
open class Service(
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository,
) {
    private val logger = LoggerFactory.getLogger(Service::class.java)

    fun addComment(
        entity: Commentable,
        content: String,
        actingUser: User,
        parentCommentId: String?,
    ): Comment {
        val entityId = entity.id
        when (entity) {
            is Post -> postRepository.existsById(entityId)
        }.let {
            if (!it) {
                throw ResourceNotFoundException(entity.type, "id", entity.id)
            }
        }

        val (threadId, depthLevel) =
            parentCommentId?.let { parentId ->
                val parent =
                    commentRepository
                        .findById(parentId)
                        .orElseThrow { ResourceNotFoundException("Parent Comment", "ID", parentId) }

                require(parent.targetEntityId == entityId && parent.targetEntityType == entity.type) {
                    "Validation failed: Parent comment does not belong to the same target entity."
                }

                val newThreadId = parent.threadId ?: parent.commentId!!
                val newDepthLevel = parent.depthLevel + 1

                newThreadId to newDepthLevel
            } ?: (null to 0)

        val comment =
            Comment(
                targetEntityType = entity.type,
                targetEntityId = entityId,
                authorUserId = actingUser.userId,
                content = content,
                status = Comment.CommentStatus.APPROVED,
                parentCommentId = parentCommentId,
                threadId = threadId,
                depthLevel = depthLevel,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now(),
                isEdited = false,
            )
        val savedComment = commentRepository.save(comment)

        return if (savedComment.threadId == null) {
            // @Query("{ '_id' : ?0 }")
            //    @Update("{ '\$set' : { 'thread_id' : ?0 } }")
            //    fun updateThreadId(commentId: String): Long
            // }
            commentRepository.updateThreadId(savedComment.commentId!!)

            savedComment.copy(threadId = savedComment.commentId)
        } else {
            savedComment
        }
    }

    fun findCommentById(commentId: String): Comment? = commentRepository.findByIdOrNull(commentId)

    @PreAuthorize("@commentSecurityService.canUpdateComment(#commentId, principal.username)")
    fun updateComment(
        commentId: String,
        newContent: String,
        actingUser: String,
    ): Comment {
        if (newContent.isBlank()) {
            throw ValidationException("Comment content cannot be empty")
        }

        val originalComment =
            commentRepository.findById(commentId).orElseThrow {
                ResourceNotFoundException("Comment", "ID", commentId)
            }

        val updatedComment =
            originalComment.copy(
                content = newContent,
                isEdited = true,
                updatedAt = LocalDateTime.now(),
            )

        return commentRepository.save(updatedComment)
    }

    @PreAuthorize("@commentSecurityService.canDeleteComment(#commentId, principal.username)")
    fun deleteComment(
        commentId: String,
        actingUserId: String,
    ) {
        val originalComment =
            commentRepository.findById(commentId).orElseThrow {
                ResourceNotFoundException("Comment", "ID", commentId)
            }

        val deletedComment =
            originalComment.copy(
                status = Comment.CommentStatus.DELETED_BY_AUTHOR,
                updatedAt = LocalDateTime.now(),
            )
        updateCommentCountForEntity(deletedComment.targetEntityType, deletedComment.targetEntityId)

        commentRepository.save(deletedComment)
    }

    private fun updateCommentCountForEntity(
        targetEntityType: String,
        targetEntityId: String,
    ) {
        val approvedCommentCount =
            commentRepository.countByTargetEntityTypeAndTargetEntityIdAndStatus(
                targetEntityType,
                targetEntityId,
                Comment.CommentStatus.APPROVED,
            )

        when (targetEntityType) {
            Post::class.simpleName -> {
                postRepository.findById(targetEntityId).ifPresent { post ->
                    postRepository.save(
                        // Error because post is not a kotlin dataclass
                        post.copy(commentCount = approvedCommentCount),
                    )
                }
            }

            else -> {
                logger.warn("Attempted to update comment count for unhandled entity type: {}", targetEntityType)
            }
        }
    }

    @PreAuthorize(
        "hasRole('ROLE_MODERATOR') or hasRole('ROLE_SYSTEM_ADMIN') or @commentSecurityService.isTargetEntityAdmin(#commentId, principal.username)",
    ) // Example roles
    fun changeCommentStatus(
        commentId: String,
        newStatus: Comment.CommentStatus,
        actingUserId: String,
    ): Comment {
        val originalComment =
            commentRepository
                .findById(commentId)
                .orElseThrow { ResourceNotFoundException("Comment", "ID", commentId) }

        // --- Authorization ---
        // In a real app, you would add a check here to ensure the actingUser
        // has moderator permissions to change a comment's status.
        // e.g., if (!userService.isModerator(actingUserId)) throw ForbiddenException(...)

        val oldStatus = originalComment.status

        val updatedComment =
            originalComment.copy(
                status = newStatus,
                updatedAt = LocalDateTime.now(),
            )

        commentRepository.save(updatedComment)
        logger.info(
            "Comment '$commentId' status changed from $oldStatus to $newStatus by moderator '$actingUserId'",
        )

        val wasApproved = oldStatus == Comment.CommentStatus.APPROVED
        val isApproved = newStatus == Comment.CommentStatus.APPROVED

        if (wasApproved != isApproved) {
            updateCommentCountForEntity(
                updatedComment.targetEntityType,
                updatedComment.targetEntityId,
            )
        }

        return updatedComment
    }

    private fun withDefaultSort(pageable: Pageable): Pageable =
        if (pageable.sort.isUnsorted) {
            PageRequest.of(pageable.pageNumber, pageable.pageSize, Sort.by(Sort.Direction.ASC, "createdAt"))
        } else {
            pageable
        }

    fun findRepliesToComment(
        parentCommentId: String,
        pageable: Pageable,
    ): Page<Comment> =
        commentRepository.findByParentCommentIdAndStatus(
            parentCommentId,
            Comment.CommentStatus.APPROVED,
            withDefaultSort(pageable),
        )

    fun findCommentsByTarget(
        targetEntityType: String,
        targetEntityId: String,
        status: Comment.CommentStatus = Comment.CommentStatus.APPROVED,
        pageable: Pageable,
    ): Page<Comment> =
        commentRepository.findByTargetEntityTypeAndTargetEntityIdAndStatus(
            targetEntityType,
            targetEntityId,
            status,
            withDefaultSort(pageable),
        )
}

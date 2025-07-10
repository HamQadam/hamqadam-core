package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "comments")
data class Comment(
    @Id
    val commentId: String? = null,
    // --- Target Information ---
    //    TODO(Enum)
    @Field("target_entity_type")
    val targetEntityType: String, // e.g., "Post", "ProjectUpdate"
    @Field("target_entity_id")
    val targetEntityId: String,
    // --- Author & Content ---
    @Field("author_user_id")
    val authorUserId: String,
    @Field("content")
    val content: String,
    @Field("status")
    val status: CommentStatus = CommentStatus.APPROVED,
    // --- Hierarchy (Threading) ---
    @Field("parent_comment_id")
    val parentCommentId: String? = null,
    @Field("thread_id")
    val threadId: String? = null, // Can be the same as commentId for root comments
    @Field("depth_level")
    val depthLevel: Int = 0,
    // --- Metadata & Interaction ---
    @Field("like_count")
    val likeCount: Long = 0,
    @Field("reaction_counts")
    val reactionCounts: Map<String, Long> = emptyMap(), // e.g., {"👍": 10}
    @Field("mentioned_user_ids")
    val mentionedUserIds: List<String> = emptyList(),
    @Field("attachments")
    val attachments: List<CommentAttachment> = emptyList(),
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,
    @LastModifiedDate
    @Field("updated_at")
    val updatedAt: LocalDateTime? = null,
    @Field("is_edited")
    val isEdited: Boolean = false,
) {
    data class CommentAttachment(
        @Field("file_name") val fileName: String,
        @Field("file_url") val fileUrl: String,
        @Field("file_type") val fileType: String,
        val size: Long? = null, // in bytes
    )

    enum class CommentStatus {
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        HIDDEN_BY_MODERATOR,
        DELETED_BY_AUTHOR,
    }
}

package ir.hamqadam.core.dto.content

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.content.PostStatus
import ir.hamqadam.core.model.content.PostType
import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.shared.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

// --- Post DTOs ---
data class PostCreationRequest(
    @field:Valid @field:NotNull val title: I18nString,
    @field:NotBlank val contentBody: String,
    val postType: PostType = PostType.ARTICLE,
    val authorType: AuthorType = AuthorType.USER,
    val status: PostStatus = PostStatus.DRAFT,
    // Optional parent link
    val parentEntityType: String?,
    val parentEntityId: UUID?,
)

data class PostUpdateRequest(
    @field:Valid val title: I18nString?,
    val contentBody: String?,
    val status: PostStatus?,
)

data class PostResponseDTO(
    val id: UUID,
    val title: I18nString,
    val contentBody: String,
    val author: UserSummaryDTO,
    val postType: PostType,
    val status: PostStatus,
    val parentEntityType: String?,
    val parentEntityId: UUID?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

// --- Document/File DTOs (from previous step, no changes needed) ---
data class DocumentResponseDTO(
    val id: UUID,
    val fileName: String,
    val fileUrl: String,
    val mimeType: String?,
    val sizeInBytes: Long?,
    val uploader: UserSummaryDTO,
    val createdAt: Instant,
)

// --- Comment DTOs ---
// --- Comment DTOs (from previous step, no changes needed) ---

data class CommentResponseDTO(
    val id: UUID,
    val content: String,
    val author: UserSummaryDTO,
    val parentEntityId: UUID,
    val parentEntityType: String,
    val parentCommentId: UUID?,
    val createdAt: Instant,
)

data class CommentCreationRequest(
    @field:NotBlank(message = "{validation.comment.content.notBlank}")
    val content: String,
    @field:NotNull
    val parentEntityId: UUID,
    @field:NotBlank
    val parentEntityType: String, // e.g., "PROJECT", "TASK"
    val parentCommentId: UUID?, // For threaded comments
)

// --- Reaction DTOs ---
data class ReactionRequest(
    @field:NotBlank val reactionType: String, // e.g., "LIKE", "HEART"
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
)

data class ReactionResponseDTO(
    val id: UUID,
    val reactionType: String,
    val reacter: UserSummaryDTO,
    val parentEntityId: UUID,
    val parentEntityType: String,
)

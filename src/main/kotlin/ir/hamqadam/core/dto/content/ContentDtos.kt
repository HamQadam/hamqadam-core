package ir.hamqadam.core.dto.content

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.content.*
import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.shared.I18nString
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

// --- Post DTOs ---
data class PostCreationRequest(
    @field:NotNull val title: I18nString,
    @field:NotBlank val contentBody: String,
    val postType: PostType = PostType.ARTICLE,
    val authorType: AuthorType = AuthorType.USER,
    val status: PostStatus = PostStatus.DRAFT,
    val parentEntityType: String?,
    val parentEntityId: UUID?
)

data class PostDto(
    val id: UUID,
    val title: I18nString,
    val contentBody: String,
    val author: UserSummaryDTO,
    val postType: PostType,
    val status: PostStatus,
    val createdAt: Instant
)

// --- Comment DTOs ---
data class CommentCreationRequest(
    @field:NotBlank val content: String,
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
    val parentCommentId: UUID?
)

data class CommentDto(
    val id: UUID,
    val content: String,
    val author: UserSummaryDTO,
    val parentEntityId: UUID,
    val parentCommentId: UUID?,
    val createdAt: Instant
)

// --- Reaction DTOs ---
data class ReactionRequest(
    @field:NotBlank val reactionType: String,
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String
)

data class ReactionDto(
    val id: UUID,
    val reactionType: String,
    val reacter: UserSummaryDTO,
    val parentEntityId: UUID
)
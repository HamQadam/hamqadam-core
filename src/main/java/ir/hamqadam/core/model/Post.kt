package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "posts")
data class Post(
    @Id
    val postId: String? = null,
    override val type: String = TYPE,
    // --- Basic Information ---
    @Field("post_type")
    val postType: String? = null, // e.g., "general_blog", "idea_proposal", "project_description", "team_intro" etc.
    @Field("title")
    val title: Map<String, String>? = null, // i18n
    @Field("author_info")
    val authorInfo: AuthorInfo? = null,
    @Field("version")
    val version: Int? = null, // Optional for versioning posts
    @Field("status")
    val status: PostStatus? = null, // Phase 1: Enum for fixed workflow stages
    @Field("visibility")
    val visibility: PostVisibility? = null,
    // --- Content ---
    @Field("content_body_type")
    val contentBodyType: ContentBodyType? = null, // Enum: MARKDOWN, HTML, RICH_TEXT_JSON
    @Field("content_body")
    val contentBody: Map<String, String>? = null, // i18n, actual content based on content_body_type
    @Field("excerpt")
    val excerpt: Map<String, String>? = null, // i18n, summary
    @Field("featured_image_url")
    val featuredImageUrl: String? = null,
    @Field("media_attachments")
    val mediaAttachments: List<MediaAttachment>? = null,
    // --- Metadata & Categorization ---
    @Field("tags")
    val tags: List<String>? = null, // Could be List<Map<String, String>> if tags are i18n objects
    @Field("category_ids")
    val categoryIds: List<String>? = null, // Assuming categories are managed elsewhere or simple strings
    @Field("language")
    val language: String? = null, // e.g., "fa", "en"
    // --- Publication & Interaction ---
    @Field("telegram_publication_info")
    val telegramPublicationInfo: TelegramPublicationInfo? = null, // Optional
    @Field("allow_comments")
    val allowComments: Boolean = false,
    @Field("comment_count")
    val commentCount: Long = 0,
    @Field("view_count")
    val viewCount: Long = 0,
    @Field("like_count")
    val likeCount: Long = 0,
    @Field("reaction_counts")
    val reactionCounts: Map<String, Long>? = null, // e.g., {"👍": 10, "❤️": 5}
    // --- Links to Other Entities ---
    @Field("linked_entity_info")
    val linkedEntityInfo: LinkedEntityInfo? = null, // If this post describes/belongs to another entity
    @Field("parent_post_id")
    val parentPostId: String? = null, // If this is a reply or part of a series
    @Field("related_post_ids")
    val relatedPostIds: List<String>? = null,
    // --- Timestamps ---
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,
    @LastModifiedDate
    @Field("updated_at")
    val updatedAt: LocalDateTime? = null,
    @Field("published_at")
    val publishedAt: LocalDateTime? = null,
    @Field("scheduled_for_publication_at")
    val scheduledForPublicationAt: LocalDateTime? = null,
) : Commentable() {
    override val id: String
        get() = postId ?: throw IllegalStateException("Post ID is null")

    companion object {
        const val TYPE = "post"
    }

    // --- Inner classes ---
    data class AuthorInfo(
        @Field("author_type")
        val authorType: AuthorType? = null, // Enum: USER, TEAM
        @Field("author_id")
        val authorId: String? = null, // UserId or TeamId
        @Field("acting_user_id")
        val actingUserId: String? = null, // User who actually performed the creation/edit
    )

    data class MediaAttachment(
        @Field("media_type")
        val mediaType: MediaType? = null, // Enum: IMAGE, VIDEO, AUDIO, DOCUMENT
        val url: String? = null,
        val caption: Map<String, String>? = null, // i18n
        @Field("alt_text")
        val altText: Map<String, String>? = null, // i18n, for images
        @Field("file_name")
        val fileName: String? = null,
        val size: Long? = null, // in bytes
    )

    data class TelegramPublicationInfo(
        @Field("telegram_message_id")
        val telegramMessageId: String? = null,
        @Field("telegram_channel_or_group_id")
        val telegramChannelOrGroupId: String? = null,
        @Field("last_synced_at")
        val lastSyncedAt: LocalDateTime? = null,
    )

    data class LinkedEntityInfo(
        @Field("entity_type")
        val entityType: String? = null, // E.g., "Project", "Team", "Routine"
        @Field("entity_id")
        val entityId: String? = null,
    )

    // --- Enums ---
    enum class AuthorType { USER, TEAM }

    enum class PostStatus { DRAFT, PENDING_APPROVAL, PUBLISHED, SCHEDULED, ARCHIVED, REJECTED }

    enum class PostVisibility { PUBLIC, UNLISTED, PRIVATE_TO_AUTHOR, TEAM_ONLY, PROJECT_MEMBERS_ONLY }

    enum class ContentBodyType { MARKDOWN, HTML, RICH_TEXT_JSON }

    enum class MediaType { IMAGE, VIDEO, AUDIO, DOCUMENT, OTHER }
}

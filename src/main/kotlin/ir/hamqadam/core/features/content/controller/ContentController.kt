package ir.hamqadam.core.features.content.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.communication.model.Reaction
import ir.hamqadam.core.features.communication.service.ReactionService
import ir.hamqadam.core.features.content.dto.CommentCreationRequest
import ir.hamqadam.core.features.content.dto.CommentResponseDTO
import ir.hamqadam.core.features.content.dto.PostCreationRequest
import ir.hamqadam.core.features.content.dto.PostResponseDTO
import ir.hamqadam.core.features.content.dto.ReactionRequest
import ir.hamqadam.core.features.content.dto.ReactionResponseDTO
import ir.hamqadam.core.features.content.model.Comment
import ir.hamqadam.core.features.content.model.Post
import ir.hamqadam.core.features.content.service.CommentService
import ir.hamqadam.core.features.content.service.PostService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/content")
@Tag(name = "Content", description = "Endpoints for managing posts, comments, and reactions.")
@SecurityRequirement(name = "bearerAuth")
class ContentController(
    private val postService: PostService,
    private val commentService: CommentService,
    private val reactionService: ReactionService,
    private val userService: UserService
) {
    // --- POST Endpoints ---
    @PostMapping("/posts")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new post")
    fun createPost(@Valid @RequestBody request: PostCreationRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<PostResponseDTO>> {
        val author = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val post = postService.createPost(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(post.toDto()))
    }

    @GetMapping("/posts/{id}")
    @PreAuthorize("isAuthenticated()") // Or make it public depending on requirements
    @Operation(summary = "Get a post by ID")
    fun getPost(@PathVariable id: UUID): ResponseEntity<ApiResponse<PostResponseDTO>> {
        val post = postService.findById(id)
        return ResponseEntity.ok(ApiResponse.success(post.toDto()))
    }

    // --- COMMENT Endpoints (from previous step) ---
    @PostMapping("/comments")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add a comment to an entity")
    fun addComment(@Valid @RequestBody request: CommentCreationRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<CommentResponseDTO>> {
        val author = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val comment = commentService.addComment(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(comment.toDto()))
    }

    // --- REACTION Endpoints ---
    @PostMapping("/reactions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add or update a reaction to an entity")
    fun addReaction(@Valid @RequestBody request: ReactionRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<ReactionResponseDTO>> {
        val reacter = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val reaction = reactionService.addOrUpdateReaction(request, reacter)
        return ResponseEntity.ok(ApiResponse.success(reaction.toDto()))
    }

    // --- Helper DTO Mappers ---
    // (In a real project, these would be in a dedicated mapper file)
    private fun Post.toDto(): PostResponseDTO {
        return PostResponseDTO(
            id = this.id,
            title = this.title,
            contentBody = this.contentBody,
            author = this.author.toSummaryDTO(),
            postType = this.postType,
            status = this.status,
            slug = this.slug,
            coverImageUrl = this.coverImageUrl,
            tags = this.tags,
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun Comment.toDto(): CommentResponseDTO {
        return CommentResponseDTO(
            id = this.id,
            content = this.content,
            author = this.author.toSummaryDTO(),
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType,
            parentCommentId = this.parentComment?.id,
            createdAt = this.createdAt
        )
    }

    private fun Reaction.toDto(): ReactionResponseDTO {
        return ReactionResponseDTO(
            id = this.id,
            reactionType = this.reactionType,
            reacter = this.reacter.toSummaryDTO(),
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType
        )
    }
}
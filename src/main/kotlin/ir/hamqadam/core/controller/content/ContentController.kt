package ir.hamqadam.core.controller.content

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.content.*
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.service.communication.ReactionService
import ir.hamqadam.core.service.content.CommentService
import ir.hamqadam.core.service.content.PostService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.*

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
    fun createPost(@Valid @RequestBody request: PostCreationRequest): ResponseEntity<ApiResponse<PostResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }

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
    fun addComment(@Valid @RequestBody request: CommentCreationRequest): ResponseEntity<ApiResponse<CommentResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val author = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val comment = commentService.addComment(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(comment.toDto()))
    }

    // --- REACTION Endpoints ---
    @PostMapping("/reactions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add or update a reaction to an entity")
    fun addReaction(@Valid @RequestBody request: ReactionRequest): ResponseEntity<ApiResponse<ReactionResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val reacter = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val reaction = reactionService.addOrUpdateReaction(request, reacter)
        return ResponseEntity.ok(ApiResponse.success(reaction.toDto()))
    }

    // --- Helper DTO Mappers ---
    // (In a real project, these would be in a dedicated mapper file)
    private fun ir.hamqadam.core.model.content.Post.toDto(): PostResponseDTO {
        return PostResponseDTO(
            id = this.id,
            title = this.title,
            contentBody = this.contentBody,
            author = this.author.toSummaryDTO(),
            postType = this.postType,
            status = this.status,
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun ir.hamqadam.core.model.content.Comment.toDto(): CommentResponseDTO {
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

    private fun ir.hamqadam.core.model.communication.Reaction.toDto(): ReactionResponseDTO {
        return ReactionResponseDTO(
            id = this.id,
            reactionType = this.reactionType,
            reacter = this.reacter.toSummaryDTO(),
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType
        )
    }
}
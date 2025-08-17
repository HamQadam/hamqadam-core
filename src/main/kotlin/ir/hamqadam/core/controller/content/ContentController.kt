package ir.hamqadam.core.controller.content

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.content.CommentCreationRequest
import ir.hamqadam.core.dto.content.PostCreationRequest
import ir.hamqadam.core.dto.content.PostDto
import ir.hamqadam.core.dto.content.ReactionRequest
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.service.content.CommentService
import ir.hamqadam.core.service.content.PostService
import ir.hamqadam.core.service.communication.ReactionService
import ir.hamqadam.core.service.auth.UserService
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
class ContentController(
    private val postService: PostService,
    private val commentService: CommentService,
    private val reactionService: ReactionService,
    private val userService: UserService
) {
    // --- POST Endpoints ---
    @PostMapping("/posts")
    @PreAuthorize("isAuthenticated()")
    fun createPost(@Valid @RequestBody request: PostCreationRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<PostDto>> {
        val author = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        val post = postService.createPost(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.Companion.success(post.toDto()))
    }

    @GetMapping("/posts/{id}")
    fun getPost(@PathVariable id: UUID): ResponseEntity<ApiResponse<PostDto>> {
        val post = postService.findById(id)
        return ResponseEntity.ok(ApiResponse.Companion.success(post.toDto()))
    }

    // --- COMMENT Endpoints ---
    @PostMapping("/comments")
    @PreAuthorize("isAuthenticated()")
    fun addComment(@Valid @RequestBody request: CommentCreationRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<CommentDto>> {
        val author = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        val comment = commentService.addComment(request, author)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.Companion.success(comment.toDto()))
    }

    // --- REACTION Endpoints ---
    @PostMapping("/reactions")
    @PreAuthorize("isAuthenticated()")
    fun addReaction(@Valid @RequestBody request: ReactionRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<ReactionDto>> {
        val reacter = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        val reaction = reactionService.addOrUpdateReaction(request, reacter)
        return ResponseEntity.ok(ApiResponse.Companion.success(reaction.toDto()))
    }
}
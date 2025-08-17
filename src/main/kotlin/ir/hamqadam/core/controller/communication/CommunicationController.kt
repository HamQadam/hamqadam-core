package ir.hamqadam.core.controller.communication

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.communication.PollCreationRequest
import ir.hamqadam.core.dto.communication.PollVoteRequest
import ir.hamqadam.core.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.service.communication.PollService
import ir.hamqadam.core.service.communication.QuestionService
import ir.hamqadam.core.service.auth.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/communication")
class CommunicationController(
    private val pollService: PollService,
    private val userService: UserService,
    private val questionService: QuestionService,
) {
    // --- POLL Endpoints ---
    @PostMapping("/polls")
    @PreAuthorize("isAuthenticated()")
    fun createPoll(@Valid @RequestBody request: PollCreationRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<*>> {
        val creator = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        val poll = pollService.createPoll(request, creator)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.Companion.success(poll)) // Return DTO
    }

    @PostMapping("/polls/vote")
    @PreAuthorize("isAuthenticated()")
    fun voteOnPoll(@Valid @RequestBody request: PollVoteRequest, @AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<*>> {
        val voter = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("User not found")
        pollService.vote(request.pollOptionId, voter)
        return ResponseEntity.ok(ApiResponse.Companion.success("Vote cast successfully"))
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()") // Or a more specific permission
    fun askQuestion(
        @Valid @RequestBody request: QuestionCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<*> {
        val asker = userService.findByEmail(userDetails.username)
        if (asker == null) {
            throw BadRequestException("Username not found!")
        }
        val createdQuestion = questionService.askQuestion(request, asker)
        // Convert to DTO before returning
        return ResponseEntity(createdQuestion, HttpStatus.CREATED)
    }
}
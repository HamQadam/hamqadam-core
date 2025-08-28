package ir.hamqadam.core.controller.communication

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.communication.*
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.model.communication.Poll
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.service.communication.PollService
import ir.hamqadam.core.service.communication.QuestionService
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

@RestController
@RequestMapping("/api/v1/communication")
@Tag(name = "Communication", description = "Endpoints for polls, questions, and messages.")
@SecurityRequirement(name = "bearerAuth")
class CommunicationController(
    private val pollService: PollService,
    private val questionService: QuestionService,
    private val userService: UserService
) {
    // --- POLL Endpoints ---
    @PostMapping("/polls")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new poll")
    fun createPoll(@Valid @RequestBody request: PollCreationRequest): ResponseEntity<ApiResponse<PollResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val creator = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val poll = pollService.createPoll(request, creator)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(poll.toDto()))
    }

    @PostMapping("/polls/vote")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Vote on a poll option")
    fun voteOnPoll(@Valid @RequestBody request: PollVoteRequest): ResponseEntity<ApiResponse<String>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val voter = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        pollService.vote(request.pollOptionId, voter)
        return ResponseEntity.ok(ApiResponse.success("Vote cast successfully"))
    }

    // --- QUESTION Endpoints ---
    @PostMapping("/questions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ask a question to another user")
    fun askQuestion(@Valid @RequestBody request: QuestionCreationRequest): ResponseEntity<ApiResponse<QuestionResponseDTO>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val userDetails = authentication.principal as UserDetails?
        if (userDetails == null) {
            throw UnauthorizedException("User not authenticated")
        }
        val asker = userService.findByEmail(userDetails.username) ?: throw UnauthorizedException("auth.user.notFound")
        val question = questionService.askQuestion(request, asker)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(question.toDto()))
    }

    // --- Helper DTO Mappers ---
    private fun Poll.toDto(): PollResponseDTO {
        // In a real app, vote counts would be calculated with a more efficient query.
        val voteCounts = this.options.associate { it.id to 0 } // Dummy implementation
        return PollResponseDTO(
            id = this.id,
            question = this.question,
            creator = this.creator.toSummaryDTO(),
            options = this.options.map { PollOptionResponseDTO(it.id, it.text, voteCounts[it.id] ?: 0) },
            closesAt = this.closesAt,
            createdAt = this.createdAt
        )
    }

    private fun Question.toDto(): QuestionResponseDTO {
        return QuestionResponseDTO(
            id = this.id,
            text = this.text,
            status = this.status.name,
            answerType = this.answerType,
            asker = this.asker.toSummaryDTO(),
            assignee = this.assignee.toSummaryDTO(),
            parentEntityId = this.targetEntityId,
            parentEntityType = this.targetEntityType,
            createdAt = this.createdAt
        )
    }
}
package ir.hamqadam.core.dto.communication

import ir.hamqadam.core.model.communication.AnswerType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.*

// --- Poll ---
data class PollCreationRequest(
    @field:NotBlank val question: String,
    @field:NotEmpty val options: List<String>
)
data class PollVoteRequest(
    @field:NotNull val pollOptionId: UUID
)

// --- Message ---
data class MessageCreationRequest(
    @field:NotBlank val content: String,
    @field:NotNull val conversationId: UUID,
    val replyToEntityId: UUID?,
    val replyToEntityType: String?
)
data class MessageDto(
    val id: UUID, val content: String, val senderId: UUID,
    val conversationId: UUID, val createdAt: Instant
)

// --- Question ---
data class QuestionCreationRequest(
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
    @field:NotNull val assigneeId: UUID,
    @field:NotBlank val text: String,
    @field:NotNull val answerType: AnswerType
)
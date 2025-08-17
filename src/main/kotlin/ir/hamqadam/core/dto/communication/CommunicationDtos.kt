package ir.hamqadam.core.dto.communication

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.communication.AnswerType
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.*

// --- Poll DTOs ---

data class PollCreationRequest(
    @field:NotBlank
    @field:Size(min = 5, max = 255)
    val question: String,

    @field:NotEmpty
    @field:Size(min = 2, message = "A poll must have at least two options.")
    val options: List<@NotBlank String>
)

data class PollVoteRequest(
    @field:NotNull
    val pollOptionId: UUID
)

data class PollResponseDTO(
    val id: UUID,
    val question: String,
    val creator: UserSummaryDTO,
    val options: List<PollOptionResponseDTO>,
    val closesAt: Instant?,
    val createdAt: Instant
)

data class PollOptionResponseDTO(
    val id: UUID,
    val text: String,
    val voteCount: Int // We can add vote count for analytics
)


// --- Question DTOs ---

data class QuestionCreationRequest(
    @field:NotNull
    val parentEntityId: UUID,

    @field:NotBlank
    val parentEntityType: String,

    @field:NotNull
    val assigneeId: UUID,

    @field:NotBlank
    val text: String,

    @field:NotNull
    val answerType: AnswerType
)

data class QuestionResponseDTO(
    val id: UUID,
    val text: String,
    val status: String,
    val answerType: AnswerType,
    val asker: UserSummaryDTO,
    val assignee: UserSummaryDTO,
    val parentEntityId: UUID,
    val parentEntityType: String,
    val createdAt: Instant
)
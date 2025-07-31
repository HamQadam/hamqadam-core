package ir.hamqadam.core.controller.dto.communication
import ir.hamqadam.core.model.communication.AnswerType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.*

data class QuestionCreationRequest(
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
    @field:NotNull val assigneeId: UUID,
    @field:NotBlank val text: String,
    @field:NotNull val answerType: AnswerType
)
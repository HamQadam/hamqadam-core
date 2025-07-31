package ir.hamqadam.core.controller.dto.gamification
import jakarta.validation.constraints.*
import java.util.*

data class KudosCreationRequest(
    @field:NotNull val receiverId: UUID,
    @field:NotBlank @field:Size(max = 500) val message: String,
    val parentEntityId: UUID?,
    val parentEntityType: String?
)
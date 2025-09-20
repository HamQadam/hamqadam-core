package ir.hamqadam.core.dto.gamification

import ir.hamqadam.core.dto.common.UserSummaryDTO
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.*

data class KudosCreationRequest(
    @field:NotNull
    val receiverId: UUID,
    @field:NotBlank
    @field:Size(max = 500)
    val message: String,
    // Optional context for the kudos
    val parentEntityId: UUID?,
    val parentEntityType: String?,
)

data class KudosResponseDTO(
    val id: UUID,
    val giver: UserSummaryDTO,
    val receiver: UserSummaryDTO,
    val message: String,
    val parentEntityId: UUID?,
    val parentEntityType: String?,
    val createdAt: Instant,
)

package ir.hamqadam.core.controller.dto.financial
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.Instant
import java.util.*

data class ExpenseCreationRequest(
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
    @field:NotNull @field:Positive val amount: BigDecimal,
    @field:NotBlank val description: String,
    @field:NotNull val transactionDate: Instant,
    val shares: List<ExpenseShareRequest>? = null
)

data class ExpenseShareRequest(
    @field:NotNull val userId: UUID,
    @field:NotNull @field:Positive val shareAmount: BigDecimal
)

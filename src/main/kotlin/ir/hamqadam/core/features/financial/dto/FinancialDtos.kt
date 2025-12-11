package ir.hamqadam.core.features.financial.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.financial.model.ExpenseCategory
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.Instant
import java.util.*

data class ExpenseCreationRequest(
    @field:NotNull val parentEntityId: UUID,
    @field:NotBlank val parentEntityType: String,
    @field:NotNull @field:Positive val amount: BigDecimal,
    @field:NotBlank val description: String,

    // [NEW]
    val category: ExpenseCategory = ExpenseCategory.OTHER,

    @field:NotNull val transactionDate: Instant,
    @field:Valid
    val shares: List<ExpenseShareRequest>? = null,
)

data class ExpenseShareRequest(
    @field:NotNull val userId: UUID,
    @field:NotNull @field:Positive val shareAmount: BigDecimal,
)

data class ExpenseResponseDTO(
    val id: UUID,
    val parentEntityId: UUID,
    val parentEntityType: String,
    val amount: BigDecimal,
    val description: String,
    val category: ExpenseCategory, // [NEW]
    val status: String,
    val transactionDate: Instant,
    val submittedBy: UserSummaryDTO,
    val shares: List<ExpenseShareResponseDTO>,
    val createdAt: Instant,
)

data class ExpenseShareResponseDTO(
    val user: UserSummaryDTO,
    val shareAmount: BigDecimal,
    val isPaid: Boolean,
)
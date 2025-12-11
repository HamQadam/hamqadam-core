package ir.hamqadam.core.features.financial.dto

import ir.hamqadam.core.share.model.AssignmentScope
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class BudgetCreationRequest(
    @field:NotBlank val name: String,
    @field:NotNull @field:Positive val amount: BigDecimal,
    @field:NotNull val scope: AssignmentScope,
    @field:NotNull val scopeId: UUID,
    @field:NotNull val startDate: Instant,
    @field:NotNull val endDate: Instant
)

data class BudgetResponseDTO(
    val id: UUID,
    val name: String,
    val totalAmount: BigDecimal,
    val spentAmount: BigDecimal, // Calculated field
    val remainingAmount: BigDecimal, // Calculated field
    val scope: AssignmentScope,
    val scopeId: UUID,
    val startDate: Instant,
    val endDate: Instant
)
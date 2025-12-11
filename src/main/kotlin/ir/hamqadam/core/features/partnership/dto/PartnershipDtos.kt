package ir.hamqadam.core.features.partnership.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.partnership.model.AllocationType
import ir.hamqadam.core.features.partnership.model.CommitmentStatus
import ir.hamqadam.core.features.partnership.model.ResourceType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.math.BigInteger
import java.time.LocalDate
import java.util.UUID

// --- Venture & Pools ---
data class VentureCreationRequest(
    @field:NotBlank val name: String
)

data class EquityPoolCreationRequest(
    @field:NotBlank val name: String,
    @field:NotNull @field:Positive val totalUnits: BigInteger // e.g. 1,000,000 shares
)

data class ProfitPoolCreationRequest(
    @field:NotBlank val periodName: String,
    @field:NotNull @field:Positive val totalAmount: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate
)

// --- Commitment (The "Give") ---
data class CommitmentCreationRequest(
    @field:NotBlank val title: String,
    @field:NotBlank val description: String,
    // Typically the user creates it for themselves, but an admin might create it for someone else
    val memberId: UUID? = null
)

data class CommitmentResponseDTO(
    val id: Long,
    val member: UserSummaryDTO,
    val title: String,
    val description: String,
    val status: CommitmentStatus,
    val creationDate: LocalDate,
    val allocations: List<AllocationResponseDTO> // Include what they get for this commitment
)

// --- Allocation (The "Get") ---
data class AllocationCreationRequest(
    @field:NotNull val commitmentId: Long,
    @field:NotNull val memberId: UUID, // Should match commitment member usually
    @field:NotNull val resourceType: ResourceType, // EQUITY, PROFIT, REWARD
    val resourceId: Long?, // ID of the specific Equity/Profit pool
    @field:NotNull val allocationType: AllocationType, // PERCENTAGE, FIXED
    @field:NotNull @field:Positive val value: BigDecimal,
    @field:NotNull val vestingDate: LocalDate,
    @field:NotBlank val description: String
)

data class AllocationResponseDTO(
    val id: Long,
    val resourceType: ResourceType,
    val allocationType: AllocationType,
    val value: BigDecimal,
    val grantDate: LocalDate,
    val vestingDate: LocalDate,
    val description: String
)

data class VentureResponseDTO(
    val id: Long,
    val name: String,
)

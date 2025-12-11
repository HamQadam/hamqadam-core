package ir.hamqadam.core.features.identity.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class OrganizationCreationRequest(
    @field:NotBlank
    @field:Size(min = 3, max = 50)
    @field:Pattern(regexp = "^[a-z0-9-]+$", message = "Handle must be lowercase alphanumeric with dashes.")
    val handle: String,

    @field:Valid
    val name: I18nString,

    val description: String?
)

data class OrganizationResponseDTO(
    val id: UUID,
    val handle: String,
    val name: I18nString,
    val description: String?,
    val owner: UserSummaryDTO,
    val logoUrl: String?,
    val createdAt: Instant
)
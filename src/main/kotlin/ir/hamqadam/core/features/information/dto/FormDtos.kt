package ir.hamqadam.core.features.information.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import java.time.Instant
import java.util.UUID

data class FormSubmissionRequestDTO(
    @field:NotBlank
    val formKey: String,

    @field:NotEmpty
    val formData: Map<String, Any>
)

data class FormSubmissionResponseDTO(
    val id: UUID,
    val formKey: String,
    val user: UserSummaryDTO?,
    val formData: Map<String, Any>,
    val createdAt: Instant
)
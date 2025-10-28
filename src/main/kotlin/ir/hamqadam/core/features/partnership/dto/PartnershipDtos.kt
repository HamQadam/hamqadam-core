package ir.hamqadam.core.features.partnership.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class VentureCreationRequest(
    @field:NotBlank
    @field:Size(min = 3, max = 100)
    val name: String,
)

data class VentureResponseDTO(
    val id: Long,
    val name: String,
)

package ir.hamqadam.core.dto.admin

import ir.hamqadam.core.dto.identity.UserResponseDTO
import jakarta.validation.constraints.NotBlank

// DTO for sending a direct message to a user via Telegram
data class SendTelegramMessageRequest(
    @field:NotBlank
    val chatId: String,

    @field:NotBlank
    val message: String
)

// DTO for listing users in the admin panel
// We can reuse UserResponseDTO or create a more specific one if needed.
// For now, we'll reuse UserResponseDTO.
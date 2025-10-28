package ir.hamqadam.core.features.auth.dto

import io.swagger.v3.oas.annotations.media.Schema
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

// In file: src/main/kotlin/ir/hamqadam/core/dto/auth/AuthDtos.kt

/**
 * Data Transfer Object for connecting a Telegram account to an existing, authenticated user.
 * The tempToken is generated via the /api/v1/auth/telegram/connect/start endpoint.
 */
data class ConnectTelegramRequest(
    val tempToken: String
)

data class UserRegistrationRequest(
    @field:Valid // Tells the validator to check the fields inside I18nString
    @field:NotNull // You might still want to ensure the object itself isn't null
    val fullName: I18nString = I18nString("", "", ""),

    @field:NotBlank(message = "{validation.email.notBlank}")
    @field:Email(message = "{validation.email.invalid}")
    val email: String = "",

    @field:NotBlank(message = "{validation.password.notBlank}")
    @field:Size(min = 8, message = "{validation.password.size}")
    val password: String = "",

    @Schema(description = "Optional phone number received.", required = false)
    val phoneNumber: String? = null,

    @Schema(description = "Optional token received when reserving a journey before sign-up.", required = false)
    val journeyReservationToken: String? = null, // ✨ [NEW] Add this field

    @Schema(description = "Optional invite code used when signing up via an invitation link.", required = false)
    val inviteCode: String? = null // ✨ [NEW] Add this field
)

data class LoginRequest(
    @field:NotBlank @field:Email
    val email: String = "",

    @field:NotBlank
    val password: String = ""
)

data class TelegramLoginStartRequest(
    @field:NotBlank
    val chatId: String = ""
)

data class TelegramRegisterStartRequest(
    @field:NotBlank
    val chatId: String = ""
)

data class TelegramRegisterCompleteRequest(
    @field:NotBlank
    val tempToken: String = "",
    @field:NotBlank
    val email: String = "",
    @field:NotBlank
    val username: String = "",
    @field:NotBlank
    val password: String = ""
)

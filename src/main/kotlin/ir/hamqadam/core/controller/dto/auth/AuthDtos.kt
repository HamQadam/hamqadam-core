package ir.hamqadam.core.controller.dto.auth

import ir.hamqadam.core.controller.dto.user.UserResponseDTO
import ir.hamqadam.core.model.shared.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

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
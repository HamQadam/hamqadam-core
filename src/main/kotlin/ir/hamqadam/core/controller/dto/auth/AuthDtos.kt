package ir.hamqadam.core.controller.dto.auth

import ir.hamqadam.core.controller.dto.user.UserResponseDTO
import ir.hamqadam.core.model.shared.I18nString
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UserRegistrationRequest(
    @field:NotBlank(message = "{validation.fullName.notBlank}")
    val fullName: I18nString,

    @field:NotBlank(message = "{validation.email.notBlank}")
    @field:Email(message = "{validation.email.invalid}")
    val email: String,

    @field:NotBlank(message = "{validation.password.notBlank}")
    @field:Size(min = 8, message = "{validation.password.size}")
    val password: String
)

data class LoginRequest(
    @field:NotBlank @field:Email
    val email: String,

    @field:NotBlank
    val password: String
)
